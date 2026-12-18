package com.jobiri.job;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface JobRepository extends JpaRepository<Job, String> {

    List<Job> findByStatusOrderByPostedOnDesc(JobStatus status);

    /** Waits for anyone else who is changing this job, so a suggestion is made only once. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Job> findWithLockById(String id);

    List<Job> findByTitleIgnoreCase(String title);
}
