package com.jobiri.candidate;

import static org.assertj.core.api.Assertions.assertThat;

import com.jobiri.activity.ActivityService;
import com.jobiri.common.HelperService;
import com.jobiri.job.FlowStep;
import com.jobiri.job.FlowStepType;
import com.jobiri.job.NextStepRule;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class FlowServiceTest {

    private final FlowService flow = new FlowService(Mockito.mock(ActivityService.class), new HelperService());

    private FlowStep step(String id, FlowStepType type, NextStepRule next) {
        return new FlowStep(id, type, id, "", 7, next);
    }

    private NextStepRule goTo(String target) {
        return new NextStepRule(target, "now", 1, "hours", "09:00");
    }

    @Test
    void followsHrChoices() {
        FlowStep test = step("test", FlowStepType.ASSESSMENT, null);
        FlowStep coding = step("coding", FlowStepType.CODING_TEST, null);
        FlowStep interview = step("interview", FlowStepType.AI_INTERVIEW, null);
        assertThat(flow.path(List.of(test, coding, interview))).extracting(FlowStep::id).containsExactly("test", "coding", "interview");
        assertThat(flow.path(List.of(step("test", FlowStepType.ASSESSMENT, goTo("interview")), coding, interview)))
                .extracting(FlowStep::id).containsExactly("test", "interview");
        assertThat(flow.path(List.of(step("test", FlowStepType.ASSESSMENT, goTo("review")), coding, interview)))
                .extracting(FlowStep::id).containsExactly("test");
        // A choice that no longer points forward is ignored.
        assertThat(flow.path(List.of(test, step("coding", FlowStepType.CODING_TEST, goTo("test")), interview)))
                .extracting(FlowStep::id).containsExactly("test", "coding", "interview");
        assertThat(flow.path(List.of())).isEmpty();
    }

    @Test
    void plansTheNextLink() {
        ZonedDateTime from = ZonedDateTime.of(2026, 12, 17, 15, 0, 0, 0, ZoneId.of("Asia/Kolkata"));
        assertThat(flow.sendAt(step("a", FlowStepType.FORM, null), from)).isEqualTo(from.toInstant());
        assertThat(flow.sendAt(step("a", FlowStepType.FORM, new NextStepRule(null, "after", 2, "days", "09:00")), from))
                .isEqualTo(from.plusDays(2).toInstant());
        assertThat(flow.sendAt(step("a", FlowStepType.FORM, new NextStepRule(null, "at", 1, "hours", "09:00")), from))
                .isEqualTo(ZonedDateTime.of(2026, 12, 18, 9, 0, 0, 0, from.getZone()).toInstant());
    }
}
