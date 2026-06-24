package com.crewhub.api.controller;

import com.crewhub.api.dto.RegisterRequest;
import com.crewhub.api.service.AgencyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AgencyService agencyService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        var result = agencyService.register(request.agencyName(), request.agencyEmail(), request.phone(),
                request.ownerName(), request.ownerEmail(), request.password());
        return ResponseEntity.ok(Map.of("agencyId", result.get("agencyId"), "userId", result.get("userId"), "name", result.get("name")));
    }
}
