package com.crewhub.api.dto;

import com.crewhub.api.entity.Assignment;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AssignmentResponse(UUID id, UUID jobId, UUID workerId, String status,
                                 Instant assignedAt, Instant expiresAt, UUID assignedBy,
                                 String jobTitle, String jobDescription, LocalDate scheduledDate,
                                 LocalTime startTime, LocalTime endTime, BigDecimal pay,
                                 String workerName, String workerPhone) {

    public static AssignmentResponse from(Assignment a) {
        var job = a.getJob();
        var worker = a.getWorker();
        return new AssignmentResponse(a.getId(), job.getId(), worker.getId(),
                a.getStatus().name(), a.getAssignedAt(), a.getExpiresAt(),
                a.getAssignedBy() != null ? a.getAssignedBy().getId() : null,
                job.getTitle(), job.getDescription(), job.getScheduledDate(),
                job.getStartTime(), job.getEndTime(), job.getPay(),
                worker.getName(), worker.getPhone());
    }
}
