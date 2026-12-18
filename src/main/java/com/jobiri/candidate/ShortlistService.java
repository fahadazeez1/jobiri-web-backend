package com.jobiri.candidate;

import com.jobiri.activity.ActivityService;
import com.jobiri.common.HelperService;
import com.jobiri.job.Job;
import com.jobiri.job.JobRepository;
import com.jobiri.job.JobStatus;
import com.jobiri.job.ShortlistCheck;
import java.time.Instant;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/** Puts the best people on the shortlist once, at the moment HR chose. HR still decides who is selected. */
@Service
@RequiredArgsConstructor
public class ShortlistService {

    private static final String HIGH_RISK = "high";
    private static final Set<CandidateStage> STAGES =
            EnumSet.of(CandidateStage.INTERVIEW_PASSED, CandidateStage.SHORTLISTED, CandidateStage.SELECTED);

    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final ActivityService activityService;
    private final HelperService helper;

    /** Runs after the interview is saved, so two people who finish together are both counted. */
    @TransactionalEventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onChange(ShortlistCheck check) {
        Job job = lock(check.jobId());
        if (job.getSuggestedAt() != null || job.getSuggestAfter() == null || job.getStatus() == JobStatus.DRAFT) {
            return;
        }
        // A closed job gets no more interviews, so there is nothing left to wait for.
        if (job.getStatus() == JobStatus.CLOSED || candidateRepository.countInterviewed(job.getId()) >= job.getSuggestAfter()) {
            suggest(job);
        }
    }

    /** HR does not want to wait for the number. */
    @Transactional
    public void suggestNow(String jobId) {
        Job job = lock(jobId);
        if (job.getSuggestedAt() != null) {
            throw helper.conflict("The suggestion for this job was already made");
        }
        if (suggest(job).isEmpty()) {
            throw helper.conflict("There is no one to add yet. People need to pass the AI interview without serious cheating flags.");
        }
    }

    /** Best interview score first, then the best test score. Nobody passed yet means it tries again after the next interview. */
    private List<Candidate> suggest(Job job) {
        List<Candidate> people = candidateRepository.findByJobIdAndStageIn(job.getId(), STAGES);
        long chosen = people.stream().filter(person -> person.getStage() != CandidateStage.INTERVIEW_PASSED).count();
        List<Candidate> best = people.stream()
                .filter(person -> person.getStage() == CandidateStage.INTERVIEW_PASSED && person.getInterview() != null)
                .filter(person -> !HIGH_RISK.equals(person.getInterview().path("risk").asString("")))
                .sorted(Comparator.comparingDouble((Candidate person) -> person.getInterview().path("overall").asDouble(0))
                        .thenComparingDouble(person -> person.getTestScore() == null ? 0 : person.getTestScore()).reversed())
                .limit(Math.max(0, job.getShortlistSize() - chosen))
                .toList();
        best.forEach(person -> person.setStage(CandidateStage.SHORTLISTED));
        if (!best.isEmpty()) {
            job.setSuggestedAt(Instant.now());
            String names = best.stream().map(Candidate::getName).collect(Collectors.joining(", "));
            activityService.log("star", "pass", "Suggested for %s: %s".formatted(job.getTitle(), names), best.size() == 1 ? best.get(0).getId() : null);
        }
        return best;
    }

    private Job lock(String jobId) {
        return jobRepository.findWithLockById(jobId).orElseThrow(() -> helper.notFound("This job does not exist"));
    }
}
