package com.crewhub.api.dto;

import com.crewhub.api.entity.Client;
import java.time.Instant;
import java.util.UUID;

public record ClientResponse(UUID id, String name, String company, String email,
                             String phone, String status, Instant createdAt) {

    public static ClientResponse from(Client c) {
        return new ClientResponse(c.getId(), c.getName(), c.getCompany(), c.getEmail(),
                c.getPhone(), c.getStatus().name(), c.getCreatedAt());
    }
}
