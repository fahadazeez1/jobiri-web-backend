package com.jobiri.interview;

import static org.assertj.core.api.Assertions.assertThat;

import com.jobiri.candidate.FlagMoment;
import com.jobiri.candidate.IntegrityFlag;
import com.jobiri.common.HelperService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InterviewRatingTest {

    private final InterviewService service = new InterviewService(null, null, null, null, null, null, null, null, null, null, new HelperService(), null);
    private final List<InterviewSkill> skills =
            List.of(new InterviewSkill("technical", "Technical", 60), new InterviewSkill("communication", "Communication", 40));

    private ScoredAnswer answer(double score) {
        return new ScoredAnswer("technical", "Q", "E", "A", "N", score, 0);
    }

    @Test
    void usesQuestionAveragesAndHrWeights() {
        // The AI says 10 for technical, but the answers to technical questions decide.
        List<SkillScore> ai = List.of(new SkillScore("technical", 10, "why"), new SkillScore("communication", 9, "clear"));
        List<SkillRating> ratings = service.rate(skills, List.of(answer(8), answer(0)), ai);
        assertThat(ratings).extracting(SkillRating::score).containsExactly(4.0, 9.0);
        assertThat(service.overall(skills, ratings)).isEqualTo(6.0);
    }

    @Test
    void givesNoMarksForASkillWithNoEvidence() {
        List<SkillRating> ratings = service.rate(skills, List.of(answer(5)), List.of());
        assertThat(ratings).extracting(SkillRating::score).containsExactly(5.0, 0.0);
        assertThat(service.overall(skills, ratings)).isEqualTo(3.0);
    }

    @Test
    void flagsOnlyWhatHrTurnedOn() {
        InterviewSession session = new InterviewSession();
        session.setLeftWindowCount(1);
        session.setManyFacesCount(2);
        session.setMoments(List.of(new SessionMoment(SessionEvent.LEFT_WINDOW, 3), new SessionMoment(SessionEvent.MANY_FACES, 65),
                new SessionMoment(SessionEvent.MANY_FACES, 80)));
        List<SecondVoice> voices = List.of(new SecondVoice(12, "tell them"));
        List<IntegrityFlag> flags = service.flags(Set.of("multiple-faces", "second-voice"), session, voices);
        assertThat(flags).extracting(IntegrityFlag::label).containsExactly("More than one face", "A second voice");
        assertThat(flags).extracting(IntegrityFlag::time).containsExactly("01:05", "00:12");
        assertThat(flags.get(0).moments()).extracting(FlagMoment::at).containsExactly(65, 80);
        assertThat(service.flags(Set.of(), session, voices)).isEmpty();
    }

    @Test
    void namesTheChecksThatNeverRan() {
        InterviewSession session = new InterviewSession();
        assertThat(service.checksNotRun(Set.of("multiple-faces", "second-voice"), session, null)).containsExactly("Faces on camera", "Second voice");
        session.setFaceCheckCount(1);
        assertThat(service.checksNotRun(Set.of("multiple-faces", "second-voice"), session, List.of())).isEmpty();
        assertThat(service.checksNotRun(Set.of(), new InterviewSession(), null)).isEmpty();
    }
}
