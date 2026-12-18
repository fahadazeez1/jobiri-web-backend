package com.jobiri.candidate;

import com.jobiri.activity.ActivityService;
import com.jobiri.common.ConstantExtension;
import com.jobiri.common.HelperService;
import com.jobiri.job.FlowStep;
import com.jobiri.job.FlowStepType;
import com.jobiri.job.NextStepRule;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Decides the next step for a candidate from the "where next" and "when" choices HR made. */
@Service
@RequiredArgsConstructor
public class FlowService {

    private final ActivityService activityService;
    private final HelperService helper;

    /** The steps people really go through. Anything HR jumps over is left out. */
    public List<FlowStep> path(List<FlowStep> steps) {
        List<FlowStep> path = new ArrayList<>();
        int index = steps.isEmpty() ? -1 : 0;
        while (index >= 0) {
            path.add(steps.get(index));
            index = nextIndex(steps, index);
        }
        return path;
    }

    public double passMark(List<FlowStep> steps, FlowStepType type) {
        return steps.stream().filter(step -> step.type() == type).findFirst().map(FlowStep::passMark).orElse(0.0);
    }

    /** The first step this person has not sent yet. */
    public Optional<FlowStep> waitingStep(List<FlowStep> steps, Candidate candidate) {
        return path(steps).stream()
                .filter(step -> step.type() != FlowStepType.HUMAN_INTERVIEW && !hasDone(candidate, step.type())).findFirst();
    }

    /** Opens the next step after a pass, and plans the message with its link. */
    public void pass(List<FlowStep> steps, Candidate candidate, FlowStepType passedType) {
        Optional<FlowStep> next = waitingStep(steps, candidate);
        candidate.setStage(stageAfter(candidate, next));
        candidate.setNextInvite(null);
        Optional<FlowStep> passed = path(steps).stream().filter(step -> step.type() == passedType).findFirst();
        if (passed.isPresent() && next.isPresent()) {
            Instant sendAt = sendAt(passed.get(), ZonedDateTime.now(ZoneId.systemDefault()));
            StepInvite invite = new StepInvite(next.get().name(), sendAt);
            String when = invite.waiting() ? "goes out on " + helper.formatWhen(sendAt) : "was sent";
            activityService.log("mail", "pass", "%s passed %s. The link to %s %s"
                    .formatted(candidate.getName(), passed.get().name(), next.get().name(), when), candidate.getId());
            candidate.setNextInvite(invite);
        }
    }

    public CandidateStage stageAfter(Candidate candidate, Optional<FlowStep> next) {
        if (next.isPresent()) {
            return next.get().type() == FlowStepType.AI_INTERVIEW ? CandidateStage.INTERVIEW_INVITED : CandidateStage.TEST_INVITED;
        }
        return candidate.getInterview() == null ? CandidateStage.INTERVIEW_INVITED : CandidateStage.INTERVIEW_PASSED;
    }

    public Instant sendAt(FlowStep step, ZonedDateTime from) {
        NextStepRule rule = Objects.requireNonNullElse(step.next(), NextStepRule.DEFAULT);
        return switch (rule.when()) {
            case "after" -> from.toInstant().plus(rule.amount(), ChronoUnit.valueOf(rule.unit().toUpperCase()));
            case "at" -> from.toLocalDate().plusDays(rule.amount()).atTime(LocalTime.parse(rule.time())).atZone(from.getZone()).toInstant();
            default -> from.toInstant();
        };
    }

    private int nextIndex(List<FlowStep> steps, int index) {
        String goTo = Objects.requireNonNullElse(steps.get(index).next(), NextStepRule.DEFAULT).goTo();
        if (ConstantExtension.REVIEW.equals(goTo)) {
            return -1;
        }
        for (int later = index + 1; later < steps.size(); later++) {
            if (steps.get(later).id().equals(goTo)) {
                return later;
            }
        }
        return index + 1 < steps.size() ? index + 1 : -1;
    }

    private boolean hasDone(Candidate candidate, FlowStepType type) {
        return switch (type) {
            case FORM -> !candidate.getFormAnswers().isEmpty();
            case RESUME_MATCH -> candidate.getResumeReport() != null;
            case ASSESSMENT -> candidate.getTestScore() != null;
            case CODING_TEST -> candidate.getCoding() != null;
            case AI_INTERVIEW -> candidate.getInterview() != null;
            case HUMAN_INTERVIEW -> false;
        };
    }
}
