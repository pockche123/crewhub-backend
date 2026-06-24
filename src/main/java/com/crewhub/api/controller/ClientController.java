package com.crewhub.api.controller;

import com.crewhub.api.dto.CreateClientRequest;
import com.crewhub.api.dto.ClientResponse;
import com.crewhub.api.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    public ResponseEntity<ClientResponse> create(@RequestHeader("X-Agency-Id") UUID agencyId,
                                                 @RequestBody CreateClientRequest request) {
        var client = clientService.create(agencyId, request.name(), request.company(), request.email(), request.phone());
        return ResponseEntity.ok(ClientResponse.from(client));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> list(@RequestHeader("X-Agency-Id") UUID agencyId) {
        return ResponseEntity.ok(clientService.listByAgency(agencyId).stream().map(ClientResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ClientResponse.from(clientService.getById(id)));
    }
}
