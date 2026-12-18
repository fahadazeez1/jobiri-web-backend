package com.jobiri.interview;

import com.jobiri.activity.ActivityService;
import com.jobiri.candidate.Candidate;
import com.jobiri.candidate.CandidateRepository;
import com.jobiri.candidate.CandidateService;
import com.jobiri.candidate.CandidateStage;
import com.jobiri.candidate.FlagMoment;
import com.jobiri.candidate.FlowService;
import com.jobiri.candidate.IntegrityFlag;
import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.FlowStepType;
import com.jobiri.job.Job;
import com.jobiri.job.JobService;
import com.jobiri.job.ShortlistCheck;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class InterviewService {

    /** The agent starts within seconds. A later start would call someone when nobody expects it. */
    private static final Duration DIAL_LIMIT = Duration.ofMinutes(1);
    private static final String VIDEO = "video";
    static final String PHONE = "phone";
    private static final String TAB_SWITCH = "tab-switch";
    private static final String FACES = "multiple-faces";
    private static final String SECOND_VOICE = "second-voice";
    private static final Set<InterviewStatus> USED_ATTEMPTS =
            EnumSet.of(InterviewStatus.LIVE, InterviewStatus.SCORING, InterviewStatus.INTERRUPTED, InterviewStatus.FAILED);
    /** The candidate's phone rang. A failed call is our own problem, so it does not count. */
    static final Set<InterviewStatus> REACHED_PHONE =
            EnumSet.of(InterviewStatus.LIVE, InterviewStatus.SCORING, InterviewStatus.COMPLETED, InterviewStatus.INTERRUPTED);

    private final InterviewSessionRepository sessionRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateService candidateService;
    private final JobService jobService;
    private final FlowService flowService;
    private final ActivityService activityService;
    private final LiveKitTokenService tokenService;
    private final LiveKitProperties liveKit;
    private final RecordingService recordingService;
    private final ApplicationEventPublisher events;
    private final HelperService helper;
    private final JsonMapper jsonMapper;

    @Transactional
    public InterviewAccess start(String candidateId) {
        tokenService.checkReady();
        Candidate candidate = candidateService.find(candidateId);
        boolean waiting = candidate.getNextInvite() != null && candidate.getNextInvite().waiting();
        if (candidate.getStage() != CandidateStage.INTERVIEW_INVITED || candidate.getInterview() != null || waiting) {
            throw helper.conflict("Your interview is not open. Refresh the page to see where you are.");
        }
        if (!jobService.interviewsBy(candidate.getJobId(), VIDEO)) {
            throw helper.conflict("This interview is by phone now. Refresh the page.");
        }
        if (sessionRepository.countByCandidateIdAndPhoneCallAndStatusIn(candidateId, false, USED_ATTEMPTS) >= ConstantExtension.MAX_INTERVIEW_ATTEMPTS) {
            throw helper.conflict("You have used all your tries for this interview. Please contact the hiring team.");
        }
        InterviewSession session = new InterviewSession();
        session.setId(UUID.randomUUID().toString());
        session.setCandidateId(candidateId);
        session.setStatus(InterviewStatus.WAITING);
        session.setTranscript(List.of());
        session.setCreatedAt(Instant.now());
        return tokenService.createAccess(sessionRepository.save(session), candidate);
    }

    public InterviewStatus status(String interviewId) {
        return findSession(interviewId).getStatus();
    }

    @Transactional
    public void addEvent(String interviewId, SessionEventRequest request) {
        SessionEvent event = request.type();
        sessionRepository.addEvent(interviewId, event == SessionEvent.LEFT_WINDOW ? 1 : 0, event == SessionEvent.NO_FACE ? 1 : 0,
                event == SessionEvent.MANY_FACES ? 1 : 0, event == SessionEvent.FACE_CHECK_ON ? 1 : 0);
        if (request.at() != null && event != SessionEvent.FACE_CHECK_ON) {
            sessionRepository.addMoment(interviewId, event.getValue(), request.at());
        }
    }

    public AgentInterview findForAgent(String interviewId) {
        InterviewSession session = findSession(interviewId);
        if (session.getStatus() != InterviewStatus.WAITING) {
            throw helper.conflict("This interview has already started");
        }
        boolean phoneCall = session.isPhoneCall();
        if (phoneCall && session.getCreatedAt().isBefore(Instant.now().minus(DIAL_LIMIT))) {
            throw helper.conflict("It is too late to start this phone call");
        }
        Candidate candidate = candidateService.find(session.getCandidateId());
        Job job = jobService.find(candidate.getJobId());
        return new AgentInterview(interviewId, candidate.getName(), job.getTitle(), ConstantExtension.ORGANISATION, job.getSkills(),
                jobService.interviewSetup(job.getId()), phoneCall ? candidate.getPhone() : null, phoneCall ? liveKit.phoneTrunk() : null);
    }

    @Transactional
    public void setStatus(String interviewId, InterviewStatus status) {
        InterviewSession session = findOpenSession(interviewId);
        if (status.isFinal()) {
            throw helper.badRequest("Send the result instead");
        }
        session.setStatus(status);
    }

    @Transactional
    public void finish(String interviewId, AgentResultRequest request) {
        InterviewSession session = findOpenSession(interviewId);
        if (!request.status().isFinal()) {
            throw helper.badRequest("The interview has not ended");
        }
        session.setStatus(request.status());
        session.setTranscript(request.transcript());
        session.setProblem(request.problem());
        session.setEndedAt(Instant.now());
        Candidate candidate = candidateService.find(session.getCandidateId());
        if (request.status() == InterviewStatus.COMPLETED) {
            saveResult(candidate, session, request);
        } else if (session.isPhoneCall() && Boolean.TRUE.equals(request.noAnswer())) {
            session.setRetryAt(nextTry(candidate));
            activityService.log("phone", "review", "The AI called %s but did not reach them".formatted(candidate.getName()), candidate.getId());
        } else {
            recordingService.delete(session);
            activityService.log("warning", "review", candidate.getName() + "'s AI interview stopped early and has no score", candidate.getId());
        }
    }

    /** Null when the AI has called as often as HR allowed. */
    private Instant nextTry(Candidate candidate) {
        CallSettings settings = jsonMapper.treeToValue(jobService.interviewSetup(candidate.getJobId()).path("calling"), CallSettings.class);
        long calls = sessionRepository.countByCandidateIdAndPhoneCallAndStatusIn(candidate.getId(), true, REACHED_PHONE);
        return calls < settings.attempts() ? settings.firstAllowed(Instant.now().plus(Duration.ofHours(settings.retryHours()))) : null;
    }

    private void saveResult(Candidate candidate, InterviewSession session, AgentResultRequest request) {
        if (candidate.getInterview() != null) {
            throw helper.conflict("This candidate already has an interview result");
        }
        Job job = jobService.find(candidate.getJobId());
        JsonNode setup = jobService.interviewSetup(job.getId());
        List<InterviewSkill> skills = List.of(jsonMapper.treeToValue(setup.path("skills"), InterviewSkill[].class));
        List<ScoredAnswer> answers = Objects.requireNonNullElse(request.answers(), List.of());
        List<SkillRating> ratings = rate(skills, answers, Objects.requireNonNullElse(request.skills(), List.of()));
        double overall = overall(skills, ratings);
        Set<String> checks = StreamSupport.stream(setup.path("integrityChecks").spliterator(), false).map(JsonNode::asString).collect(Collectors.toSet());
        if (session.isPhoneCall()) {
            // A phone has no camera and no browser tab.
            checks.retainAll(Set.of(SECOND_VOICE));
        }
        List<IntegrityFlag> flags = flags(checks, session, Objects.requireNonNullElse(request.secondVoices(), List.of()));
        InterviewResult result = new InterviewResult(session.isPhoneCall() ? PHONE : VIDEO, request.durationSeconds(), overall, ratings, answers,
                risk(flags), flags, checksNotRun(checks, session, request.secondVoices()),
                session.getRecordingBytes() > 0 ? session.getId() : null, request.summary());
        candidate.setInterview(jsonMapper.valueToTree(result));
        boolean passed = overall >= flowService.passMark(job.getSteps(), FlowStepType.AI_INTERVIEW);
        // HR may have decided already while the interview was running.
        if (candidate.getStage() == CandidateStage.INTERVIEW_INVITED) {
            if (passed) {
                flowService.pass(job.getSteps(), candidate, FlowStepType.AI_INTERVIEW);
            } else {
                candidate.setStage(CandidateStage.INTERVIEW_FAILED);
                candidate.setNextInvite(null);
            }
        }
        activityService.log("audio", passed ? "pass" : "reject",
                "%s %s the AI interview with %s out of 10".formatted(candidate.getName(), passed ? "passed" : "did not pass", overall),
                candidate.getId());
        candidateRepository.save(candidate);
        events.publishEvent(new ShortlistCheck(job.getId()));
    }

    /** Only the checks that HR turned on become flags. They never change the score. */
    List<IntegrityFlag> flags(Set<String> checks, InterviewSession session, List<SecondVoice> secondVoices) {
        List<IntegrityFlag> flags = new ArrayList<>();
        if (checks.contains(TAB_SWITCH) && session.getLeftWindowCount() > 0) {
            flags.add(IntegrityFlag.leftWindow(session.getLeftWindowCount(), "the interview", moments(session, SessionEvent.LEFT_WINDOW)));
        }
        if (checks.contains(FACES) && session.getManyFacesCount() > 0) {
            flags.add(IntegrityFlag.manyFaces(session.getManyFacesCount(), moments(session, SessionEvent.MANY_FACES)));
        }
        if (checks.contains(FACES) && session.getNoFaceCount() > 0) {
            flags.add(IntegrityFlag.noFace(session.getNoFaceCount(), moments(session, SessionEvent.NO_FACE)));
        }
        if (checks.contains(SECOND_VOICE) && !secondVoices.isEmpty()) {
            flags.add(IntegrityFlag.secondVoice(secondVoices.stream().map(voice -> new FlagMoment(voice.startsAt(), voice.text())).toList()));
        }
        return flags;
    }

    private List<FlagMoment> moments(InterviewSession session, SessionEvent type) {
        return Objects.requireNonNullElse(session.getMoments(), List.<SessionMoment>of()).stream()
                .filter(moment -> moment.type() == type).map(moment -> new FlagMoment(moment.at(), null)).toList();
    }

    List<String> checksNotRun(Set<String> checks, InterviewSession session, List<SecondVoice> secondVoices) {
        List<String> missing = new ArrayList<>();
        if (checks.contains(FACES) && session.getFaceCheckCount() == 0) {
            missing.add("Faces on camera");
        }
        if (checks.contains(SECOND_VOICE) && secondVoices == null) {
            missing.add("Second voice");
        }
        return missing;
    }

    private String risk(List<IntegrityFlag> flags) {
        return switch (flags.size()) {
            case 0 -> "low";
            case 1 -> "medium";
            default -> "high";
        };
    }

    /** A skill with its own questions gets their average. Other skills, such as communication, use the AI's score for the whole talk. */
    List<SkillRating> rate(List<InterviewSkill> skills, List<ScoredAnswer> answers, List<SkillScore> aiScores) {
        Map<String, Double> averages = answers.stream()
                .collect(Collectors.groupingBy(ScoredAnswer::skillId, Collectors.averagingDouble(ScoredAnswer::score)));
        Map<String, SkillScore> byAi = aiScores.stream().collect(Collectors.toMap(SkillScore::skillId, Function.identity(), (first, second) -> first));
        return skills.stream().map(skill -> {
            SkillScore aiScore = byAi.getOrDefault(skill.id(), new SkillScore(skill.id(), 0, "Not enough was said to rate this."));
            double score = averages.getOrDefault(skill.id(), aiScore.score());
            return new SkillRating(skill.id(), skill.name(), helper.round(score), aiScore.evidence());
        }).toList();
    }

    double overall(List<InterviewSkill> skills, List<SkillRating> ratings) {
        Map<String, Double> scores = ratings.stream().collect(Collectors.toMap(SkillRating::skillId, SkillRating::score));
        double weights = skills.stream().mapToDouble(InterviewSkill::weight).sum();
        double total = skills.stream().mapToDouble(skill -> skill.weight() * scores.getOrDefault(skill.id(), 0.0)).sum();
        return weights == 0 ? 0 : helper.round(total / weights);
    }

    private InterviewSession findOpenSession(String interviewId) {
        InterviewSession session = findSession(interviewId);
        if (session.getStatus().isFinal()) {
            throw helper.conflict("This interview has already ended");
        }
        return session;
    }

    private InterviewSession findSession(String interviewId) {
        return sessionRepository.findById(interviewId).orElseThrow(() -> helper.notFound("This interview does not exist"));
    }
}
