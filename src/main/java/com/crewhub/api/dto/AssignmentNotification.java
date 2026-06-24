package com.crewhub.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AssignmentNotification(UUID assignmentId, UUID jobId, String jobTitle,
                                     LocalDate scheduledDate, LocalTime startTime,
                                     LocalTime endTime, BigDecimal pay, Instant expiresAt) {}
