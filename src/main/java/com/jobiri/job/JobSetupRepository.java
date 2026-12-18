package com.jobiri.job;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobSetupRepository extends JpaRepository<JobSetup, Long> {

    Optional<JobSetup> findByJobIdAndType(String jobId, SetupType type);

    List<JobSetup> findByJobId(String jobId);

    List<JobSetup> findByType(SetupType type);

    List<JobSetup> findByJobIdIn(Collection<String> jobIds);
}
