package com.crewhub.api.dto;

import com.crewhub.api.entity.Job;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record JobResponse(UUID id, UUID clientId, UUID siteId, String title, String description,
                          List<String> requiredSkills, LocalDate scheduledDate,
                          LocalTime startTime, LocalTime endTime, BigDecimal pay,
                          int slotsNeeded, String assignmentMode, String status,
                          String notes, Instant createdAt) {

    public static JobResponse from(Job j) {
        return new JobResponse(j.getId(), j.getClient().getId(),
                j.getSite() != null ? j.getSite().getId() : null,
                j.getTitle(), j.getDescription(), j.getRequiredSkills(),
                j.getScheduledDate(), j.getStartTime(), j.getEndTime(), j.getPay(),
                j.getSlotsNeeded(), j.getAssignmentMode().name(), j.getStatus().name(),
                j.getNotes(), j.getCreatedAt());
    }
}
