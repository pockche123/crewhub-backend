package com.crewhub.api.dto;

import com.crewhub.api.entity.Worker;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record WorkerResponse(UUID id, UUID userId, String name, String phone, String email,
                             List<String> skills, String status, Instant createdAt) {

    public static WorkerResponse from(Worker w) {
        return new WorkerResponse(w.getId(), w.getUser() != null ? w.getUser().getId() : null,
                w.getName(), w.getPhone(), w.getEmail(),
                w.getSkills(), w.getStatus().name(), w.getCreatedAt());
    }
}
