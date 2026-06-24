package com.crewhub.api.controller;

import com.crewhub.api.dto.CreateWorkerRequest;
import com.crewhub.api.dto.WorkerResponse;
import com.crewhub.api.entity.Worker;
import com.crewhub.api.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;

    @PostMapping
    public ResponseEntity<WorkerResponse> create(@RequestHeader("X-Agency-Id") UUID agencyId,
                                                 @RequestBody CreateWorkerRequest request) {
        var worker = workerService.create(agencyId, request.name(), request.phone(),
                request.email(), request.skills(), request.password());
        return ResponseEntity.ok(WorkerResponse.from(worker));
    }

    @GetMapping
    public ResponseEntity<List<WorkerResponse>> list(@RequestHeader("X-Agency-Id") UUID agencyId) {
        return ResponseEntity.ok(workerService.listByAgency(agencyId).stream().map(WorkerResponse::from).toList());
    }

    @GetMapping("/available")
    public ResponseEntity<List<WorkerResponse>> available(
            @RequestHeader("X-Agency-Id") UUID agencyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime) {
        List<Worker> workers;
        if (startTime != null && endTime != null) {
            workers = workerService.findAvailable(agencyId, date, startTime, endTime);
        } else {
            workers = workerService.findAvailable(agencyId, date);
        }
        return ResponseEntity.ok(workers.stream().map(WorkerResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkerResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(WorkerResponse.from(workerService.getById(id)));
    }
}
