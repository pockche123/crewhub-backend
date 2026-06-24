package com.crewhub.api.dto;

import java.util.UUID;

public record AssignRequest(UUID jobId, UUID workerId, UUID assignedBy) {}
