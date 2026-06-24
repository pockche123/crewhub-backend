package com.crewhub.api.dto;

import java.util.List;

public record CreateWorkerRequest(String name, String phone, String email, List<String> skills, String password) {}
