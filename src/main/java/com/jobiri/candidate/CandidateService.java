package com.jobiri.candidate;

import com.jobiri.activity.ActivityService;
import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.FlowStep;
import com.jobiri.job.FlowStepType;
import com.jobiri.job.Job;
import com.jobiri.job.JobService;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private static final Set<CandidateStage> OPEN_STAGES = EnumSet.of(CandidateStage.TEST_INVITED, CandidateStage.INTERVIEW_INVITED);

    private final CandidateRepository candidateRepository;
    private final JobService jobService;
    private final FlowService flowService;
    private final ActivityService activityService;
    private final HelperService helper;

    public List<Candidate> findAll(String jobId) {
        return jobId == null ? candidateRepository.findByOrderByAppliedOnDesc() : candidateRepository.findByJobIdOrderByAppliedOnDesc(jobId);
    }

    public Candidate find(String candidateId) {
        return candidateRepository.findById(candidateId).orElseThrow(() -> helper.notFound("This candidate does not exist"));
    }

    public boolean hasApplied(String jobId, String email) {
        return candidateRepository.existsByJobIdAndEmail(jobId, helper.normaliseEmail(email));
    }

    /** Returns the earlier application, or null for someone new. */
    @Transactional
    public Candidate verify(String jobId, VerifyRequest request) {
        if (!ConstantExtension.DEMO_OTP.equals(request.code())) {
            throw helper.badRequest("That code is not correct. Check it and try again.");
        }
        Candidate earlier = candidateRepository.findByJobIdAndEmail(jobId, helper.normaliseEmail(request.email())).orElse(null);
        if (earlier != null) {
            return earlier;
        }
        Job job = jobService.findLive(jobId);
        boolean startsWithInterview = flowService.path(job.getSteps()).stream().findFirst()
                .filter(step -> step.type() == FlowStepType.AI_INTERVIEW).isPresent();
        if (!startsWithInterview) {
            return null;
        }
        // No test saves this person first, so the application begins here.
        Candidate candidate = newCandidate(jobId, request.name(), request.email(), request.phone());
        candidate.setStage(CandidateStage.INTERVIEW_INVITED);
        return candidateRepository.save(candidate);
    }

    /** Saves one step, then opens the next one only if this one was passed. */
    @Transactional
    public Candidate submitStep(StepRequest request) {
        Job job = jobService.find(request.jobId());
        Candidate candidate = candidateRepository.findByJobIdAndEmail(job.getId(), helper.normaliseEmail(request.email()))
                .orElseGet(() -> newCandidate(jobService.findLive(job.getId()).getId(), request.name(), request.email(), request.phone()));
        boolean isNext = flowService.waitingStep(job.getSteps(), candidate).map(FlowStep::type).filter(type -> type == request.type()).isPresent();
        boolean isClosed = !OPEN_STAGES.contains(candidate.getStage()) || (candidate.getNextInvite() != null && candidate.getNextInvite().waiting());
        if (!isNext || isClosed) {
            throw helper.conflict("This step is not open for you. Refresh the page to see where you are.");
        }
        CandidateStage failed = saveResult(candidate, request, flowService.passMark(job.getSteps(), request.type()));
        addFlags(candidate, request, stepName(request.type()));
        if (failed == null) {
            candidateRepository.save(candidate);
            flowService.pass(job.getSteps(), candidate, request.type());
        } else {
            candidate.setStage(failed);
            candidate.setNextInvite(null);
        }
        return candidateRepository.save(candidate);
    }

    @Transactional
    public Candidate saveDetails(String candidateId, DetailsRequest request) {
        Candidate candidate = find(candidateId);
        candidate.setCity(request.city());
        candidate.setCurrentRole(request.currentRole());
        candidate.setExperienceYears(request.experienceYears());
        candidate.setNoticePeriod(request.noticePeriod());
        candidate.setExpectedCtc(request.expectedCtc());
        candidate.setSkills(request.skills());
        candidate.setPhone(request.phone());
        return candidateRepository.save(candidate);
    }

    @Transactional
    public List<Candidate> moveStage(MoveStageRequest request) {
        List<Candidate> moved = candidateRepository.findAllById(request.candidateIds());
        if (moved.isEmpty()) {
            throw helper.notFound("These candidates do not exist");
        }
        moved.forEach(candidate -> {
            candidate.setStage(request.stage());
            candidate.setMovedByAdmin(true);
            candidate.setNextInvite(null);
        });
        boolean single = moved.size() == 1;
        String who = single ? moved.get(0).getName() : moved.size() + " candidates";
        CandidateStage stage = request.stage();
        activityService.log(stage.getIcon(), stage.getTone(), who + " " + stage.getEvent(), single ? moved.get(0).getId() : null);
        return candidateRepository.saveAll(moved);
    }

    /** Sends the waiting link now, instead of at the planned time. */
    @Transactional
    public Candidate sendInviteNow(String candidateId) {
        Candidate candidate = find(candidateId);
        StepInvite invite = candidate.getNextInvite();
        if (invite != null) {
            candidate.setNextInvite(new StepInvite(invite.stepName(), Instant.now()));
            activityService.log("mail", "neutral", "The link to %s was sent to %s".formatted(invite.stepName(), candidate.getName()), candidateId);
        }
        return candidateRepository.save(candidate);
    }

    /** Stores the answers, and returns the failed stage, or null for a pass. */
    private CandidateStage saveResult(Candidate candidate, StepRequest request, double passMark) {
        return switch (request.type()) {
            case FORM -> {
                List<FormAnswer> answers = required(request.formAnswers());
                candidate.setFormAnswers(answers);
                yield answers.stream().allMatch(FormAnswer::accepted) ? null : CandidateStage.FORM_FAILED;
            }
            case RESUME_MATCH -> {
                JsonNode report = required(request.resumeReport());
                double score = report.path("score").asDouble(0);
                candidate.setResumeReport(report);
                candidate.setResumeMatch((double) Math.round(score * ConstantExtension.MAX_SCORE));
                yield score >= passMark ? null : CandidateStage.RESUME_FAILED;
            }
            case ASSESSMENT -> {
                candidate.setTestScore(required(request.testScore()));
                candidate.setTestAnswers(required(request.testAnswers()));
                yield request.testScore() >= passMark ? null : CandidateStage.ASSESSMENT_FAILED;
            }
            case CODING_TEST -> {
                candidate.setCoding(required(request.coding()));
                yield request.coding().path("score").asDouble(0) >= passMark ? null : CandidateStage.CODING_FAILED;
            }
            case AI_INTERVIEW, HUMAN_INTERVIEW -> throw helper.badRequest("An interview cannot be sent this way");
        };
    }

    private void addFlags(Candidate candidate, StepRequest request, String stepName) {
        List<IntegrityFlag> flags = new ArrayList<>(candidate.getTestFlags());
        if (request.flags() != null) {
            flags.addAll(request.flags());
        }
        if (request.tabSwitches() > 0) {
            flags.add(IntegrityFlag.leftWindow(request.tabSwitches(), stepName, List.of()));
        }
        candidate.setTestFlags(flags);
    }

    private String stepName(FlowStepType type) {
        return switch (type) {
            case FORM -> "the form";
            case RESUME_MATCH -> "the resume step";
            case ASSESSMENT -> "the test";
            case CODING_TEST -> "the coding test";
            case AI_INTERVIEW, HUMAN_INTERVIEW -> "the interview";
        };
    }

    private <T> T required(T value) {
        if (value == null || (value instanceof JsonNode node && node.isNull())) {
            throw helper.badRequest("The answers for this step are missing");
        }
        return value;
    }

    private Candidate newCandidate(String jobId, String name, String email, String phone) {
        Candidate candidate = new Candidate();
        candidate.setId(UUID.randomUUID().toString());
        candidate.setJobId(jobId);
        candidate.setName(name.trim());
        candidate.setEmail(helper.normaliseEmail(email));
        candidate.setPhone(phone);
        candidate.setCity("");
        candidate.setCurrentRole("");
        candidate.setNoticePeriod("");
        candidate.setSkills(List.of());
        candidate.setEducation("");
        candidate.setSource(ConstantExtension.DEFAULT_SOURCE);
        candidate.setWorkHistory(JsonNodeFactory.instance.arrayNode());
        candidate.setAppliedOn(Instant.now());
        candidate.setFormAnswers(List.of());
        candidate.setTestAnswers(JsonNodeFactory.instance.arrayNode());
        candidate.setTestFlags(List.of());
        candidate.setStage(CandidateStage.TEST_INVITED);
        return candidate;
    }
}
