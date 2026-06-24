package com.crewhub.api.repository;

import com.crewhub.api.entity.Job;
import com.crewhub.api.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    List<Job> findByAgencyId(UUID agencyId);
    List<Job> findByAgencyIdAndStatus(UUID agencyId, JobStatus status);
    List<Job> findByAgencyIdAndScheduledDate(UUID agencyId, LocalDate date);
}
