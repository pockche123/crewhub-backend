package com.crewhub.api.repository;

import com.crewhub.api.entity.Assignment;
import com.crewhub.api.enums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {

    @Query("SELECT a FROM Assignment a JOIN FETCH a.job JOIN FETCH a.worker WHERE a.job.id = :jobId")
    List<Assignment> findByJobId(UUID jobId);

    @Query("SELECT a FROM Assignment a JOIN FETCH a.job JOIN FETCH a.worker WHERE a.worker.id = :workerId")
    List<Assignment> findByWorkerId(UUID workerId);

    @Query("SELECT a.worker.id FROM Assignment a WHERE a.job.scheduledDate = :date AND a.status IN ('PENDING','ACCEPTED') AND a.job.startTime < :endTime AND a.job.endTime > :startTime")
    List<UUID> findAssignedWorkerIdsOnDateAndTimeOverlap(LocalDate date, LocalTime startTime, LocalTime endTime);

    @Query("SELECT a.worker.id FROM Assignment a WHERE a.job.scheduledDate = :date AND a.status IN ('PENDING','ACCEPTED')")
    List<UUID> findAssignedWorkerIdsOnDate(LocalDate date);

    long countByJobIdAndStatusIn(UUID jobId, List<AssignmentStatus> statuses);

    List<Assignment> findByStatusAndExpiresAtBefore(AssignmentStatus status, Instant now);
}
