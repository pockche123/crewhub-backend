package com.crewhub.api.dto;

import com.crewhub.api.enums.AssignmentMode;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record CreateJobRequest(UUID clientId, UUID siteId, String title, String description,
                               List<String> requiredSkills, LocalDate scheduledDate,
                               LocalTime startTime, LocalTime endTime, BigDecimal pay,
                               int slotsNeeded, AssignmentMode assignmentMode) {}
