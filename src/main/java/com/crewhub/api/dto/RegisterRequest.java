package com.crewhub.api.dto;

public record RegisterRequest(String agencyName, String agencyEmail, String phone,
                              String ownerName, String ownerEmail, String password) {}
