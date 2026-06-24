package com.crewhub.api.controller;

import com.crewhub.api.dto.CreateJobRequest;
import com.crewhub.api.dto.JobResponse;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> create(@RequestHeader("X-Agency-Id") UUID agencyId,
                                              @RequestBody CreateJobRequest request) {
        var job = jobService.create(agencyId, request.clientId(), request.siteId(), request.title(),
                request.description(), request.requiredSkills(), request.scheduledDate(),
                request.startTime(), request.endTime(), request.pay(), request.slotsNeeded(),
                request.assignmentMode());
        return ResponseEntity.ok(JobResponse.from(job));
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> list(@RequestHeader("X-Agency-Id") UUID agencyId,
                                                  @RequestParam(required = false) JobStatus status) {
        var jobs = status != null ? jobService.listByStatus(agencyId, status) : jobService.listByAgency(agencyId);
        return ResponseEntity.ok(jobs.stream().map(JobResponse::from).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(JobResponse.from(jobService.getById(id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<JobResponse> updateStatus(@PathVariable UUID id, @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(JobResponse.from(jobService.updateStatus(id, request.status())));
    }

    public record UpdateStatusRequest(JobStatus status) {}
}
