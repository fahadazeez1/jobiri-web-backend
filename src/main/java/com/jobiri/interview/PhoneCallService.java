package com.jobiri.interview;

import com.jobiri.activity.ActivityService;
import com.jobiri.candidate.Candidate;
import com.jobiri.candidate.CandidateRepository;
import com.jobiri.candidate.CandidateService;
import com.jobiri.candidate.CandidateStage;
import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.JobService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

/** Starts AI interviews by phone. The agent dials, because it must be in the call when the candidate answers. */
@Slf4j
@Service
@RequiredArgsConstructor
public class PhoneCallService {

    private static final String CANDIDATE = "candidate";
    private static final String OUTSIDE_HOURS = "The candidate was ready outside the calling hours";
    /** Dialling and ringing are over by then, so a call that still waits never started. */
    private static final Duration RING_LIMIT = Duration.ofMinutes(2);
    /** A call that is still open after this was lost, so it must not block a new one. */
    private static final Duration CALL_LIMIT = Duration.ofHours(1);

    private final InterviewSessionRepository sessionRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateService candidateService;
    private final JobService jobService;
    private final ActivityService activityService;
    private final LiveKitProperties liveKit;
    private final LiveKitTokenService tokenService;
    private final LiveKitDispatcher dispatcher;
    private final TransactionTemplate transaction;
    private final HelperService helper;
    private final JsonMapper jsonMapper;

    /** The session is committed first, because the agent reads it as soon as it is sent. */
    public PhoneCall call(String candidateId, String phone) {
        tokenService.checkReady();
        if (liveKit.phoneTrunk().isBlank()) {
            throw helper.unavailable("Phone calls are not set up yet. Add SIP_TRUNK_ID to the .env file and restart the backend.");
        }
        InterviewSession session = transaction.execute(status -> reserve(candidateId, phone));
        try {
            dispatcher.sendAgent(session.getId());
        } catch (RestClientException error) {
            log.warn("LiveKit did not accept the call: {}", error.getMessage());
            session.setStatus(InterviewStatus.FAILED);
            session.setProblem("The call could not start");
            sessionRepository.save(session);
            throw helper.unavailable("LiveKit could not start the call. Check your internet and the LiveKit keys, then try again.");
        }
        return toCall(session);
    }

    /**
     * The candidate reached their phone interview, so the AI rings them, or plans it for when calls are allowed.
     * Opening the page again does not ring again. Only the candidate's own click does, and it works at any hour.
     */
    public PhoneCall callOnArrival(String candidateId, boolean again) {
        PhoneCall latest = latest(candidateId);
        if (latest != null && !again) {
            return latest;
        }
        Candidate candidate = candidateService.find(candidateId);
        if (candidate.getNextInvite() != null && candidate.getNextInvite().waiting()) {
            throw helper.conflict("Your interview is not open yet. Refresh the page to see where you are.");
        }
        return again || settings(candidate).allows(Instant.now())
                ? call(candidateId, candidate.getPhone())
                : toCall(transaction.execute(status -> plan(candidateId)));
    }

    /** Null when this person was never called. */
    private PhoneCall latest(String candidateId) {
        return sessionRepository.findFirstByCandidateIdAndPhoneCallTrueOrderByCreatedAtDesc(candidateId).map(this::toCall).orElse(null);
    }

    /** Every call to this person, newest first. */
    public List<PhoneCall> history(String candidateId) {
        return sessionRepository.findByCandidateIdAndPhoneCallTrueOrderByCreatedAtDesc(candidateId).stream().map(this::toCall).toList();
    }

    /** Calls again people who did not answer, as often as HR allowed. */
    @Scheduled(fixedDelay = 60_000, initialDelay = 60_000)
    public void callAgain() {
        for (InterviewSession due : sessionRepository.findByRetryAtLessThanEqual(Instant.now())) {
            Candidate candidate = candidateRepository.findById(due.getCandidateId()).orElse(null);
            if (candidate != null && !settings(candidate).allows(Instant.now())) {
                continue;
            }
            transaction.executeWithoutResult(status -> sessionRepository.stopRetries(due.getCandidateId()));
            if (candidate == null || !isWaitingForInterview(candidate)) {
                continue;
            }
            try {
                call(candidate.getId(), candidate.getPhone());
            } catch (ResponseStatusException error) {
                activityService.log("warning", "review", "Could not call %s again. %s".formatted(candidate.getName(), error.getReason()), candidate.getId());
            }
        }
    }

    private InterviewSession reserve(String candidateId, String phone) {
        Candidate candidate = lockForCall(candidateId);
        CallSettings settings = settings(candidate);
        String number = helper.toIndianMobile(phone);
        if (number.startsWith(ConstantExtension.SAMPLE_PHONE_START)) {
            throw helper.badRequest("This is a made-up sample number, and it could belong to a stranger. Enter the candidate's real number.");
        }
        List<InterviewSession> sessions = sessionRepository.findByCandidateId(candidateId);
        if (sessions.stream().anyMatch(this::isActive)) {
            throw helper.conflict("%s is already in an interview or being called".formatted(candidate.getName()));
        }
        long calls = sessions.stream()
                .filter(session -> session.isPhoneCall() && InterviewService.REACHED_PHONE.contains(session.getStatus())).count();
        if (calls >= settings.attempts()) {
            throw helper.conflict("%s was called %d times, which is this job's limit. You can raise it in the AI interview setup."
                    .formatted(candidate.getName(), calls));
        }
        candidate.setPhone(number);
        sessionRepository.stopRetries(candidateId);
        return sessionRepository.save(newSession(candidateId, InterviewStatus.WAITING));
    }

    /** Nobody is called now. The next check after the opening hour makes the call, and this does not count as a try. */
    private InterviewSession plan(String candidateId) {
        Candidate candidate = lockForCall(candidateId);
        sessionRepository.stopRetries(candidateId);
        InterviewSession session = newSession(candidateId, InterviewStatus.FAILED);
        session.setProblem(OUTSIDE_HOURS);
        session.setRetryAt(settings(candidate).firstAllowed(Instant.now()));
        return sessionRepository.save(session);
    }

    /** The lock makes a second click wait, so one person never gets two calls at once. */
    private Candidate lockForCall(String candidateId) {
        Candidate candidate = candidateRepository.findWithLockById(candidateId).orElseGet(() -> candidateService.find(candidateId));
        if (!isWaitingForInterview(candidate)) {
            throw helper.conflict("%s is not waiting for an AI interview".formatted(candidate.getName()));
        }
        if (!jobService.interviewsBy(candidate.getJobId(), InterviewService.PHONE)) {
            throw helper.conflict("Choose phone in this job's AI interview setup first");
        }
        return candidate;
    }

    private InterviewSession newSession(String candidateId, InterviewStatus status) {
        InterviewSession session = new InterviewSession();
        session.setId(UUID.randomUUID().toString());
        session.setCandidateId(candidateId);
        session.setPhoneCall(true);
        session.setStatus(status);
        session.setTranscript(List.of());
        session.setCreatedAt(Instant.now());
        return session;
    }

    private boolean isWaitingForInterview(Candidate candidate) {
        return candidate.getStage() == CandidateStage.INTERVIEW_INVITED && candidate.getInterview() == null;
    }

    private CallSettings settings(Candidate candidate) {
        return jsonMapper.treeToValue(jobService.interviewSetup(candidate.getJobId()).path("calling"), CallSettings.class);
    }

    /** A browser that only opened the interview page has not started talking, so it does not count. */
    private boolean isActive(InterviewSession session) {
        return switch (session.getStatus()) {
            case WAITING -> session.isPhoneCall() && isYoungerThan(session, RING_LIMIT);
            case LIVE, SCORING -> isYoungerThan(session, CALL_LIMIT);
            default -> false;
        };
    }

    private boolean isYoungerThan(InterviewSession session, Duration limit) {
        return session.getCreatedAt().isAfter(Instant.now().minus(limit));
    }

    private PhoneCall toCall(InterviewSession session) {
        if (!session.getStatus().isFinal() && !isActive(session)) {
            return new PhoneCall(session.getId(), InterviewStatus.FAILED, "The AI agent did not finish the call. Check that it is running.",
                    session.getCreatedAt(), null, null, null, false);
        }
        return new PhoneCall(session.getId(), session.getStatus(), session.getProblem(), session.getCreatedAt(), session.getRetryAt(),
                session.getTalkSeconds(), lastWords(session), OUTSIDE_HOURS.equals(session.getProblem()));
    }

    private String lastWords(InterviewSession session) {
        return Objects.requireNonNullElse(session.getTranscript(), List.<TranscriptLine>of()).stream()
                .filter(line -> CANDIDATE.equals(line.speaker())).map(TranscriptLine::text).reduce((first, second) -> second).orElse(null);
    }
}
