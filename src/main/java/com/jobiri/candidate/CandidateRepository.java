package com.jobiri.candidate;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface CandidateRepository extends JpaRepository<Candidate, String> {

    /** Waits for anyone else who is calling this person, so they get only one call. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Candidate> findWithLockById(String id);

    List<Candidate> findByOrderByAppliedOnDesc();

    List<Candidate> findByJobIdOrderByAppliedOnDesc(String jobId);

    Optional<Candidate> findByJobIdAndEmail(String jobId, String email);

    boolean existsByJobIdAndEmail(String jobId, String email);

    List<Candidate> findByJobIdAndStageIn(String jobId, Collection<CandidateStage> stages);

    @Query(value = """
            SELECT COUNT(*)
            FROM candidate
            WHERE job_id = :jobId AND JSON_TYPE(interview) <> 'NULL'
            """, nativeQuery = true)
    long countInterviewed(String jobId);

    @Query(value = """
            SELECT job_id AS jobId, COUNT(*) AS total
            FROM candidate
            GROUP BY job_id
            """, nativeQuery = true)
    List<ApplicantCount> countApplicants();
}
