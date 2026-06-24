package com.crewhub.api.controller;

import com.crewhub.api.dto.AssignmentResponse;
import com.crewhub.api.dto.RespondRequest;
import com.crewhub.api.service.AssignmentService;
import com.crewhub.api.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/worker/me")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkerPortalController {

    private final WorkerService workerService;
    private final AssignmentService assignmentService;

    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentResponse>> myAssignments(@RequestHeader("X-User-Id") UUID userId) {
        var worker = workerService.getByUserId(userId);
        return ResponseEntity.ok(assignmentService.listByWorker(worker.getId())
                .stream().map(AssignmentResponse::from).toList());
    }

    @PostMapping("/jobs/{jobId}/claim")
    @Transactional
    public ResponseEntity<AssignmentResponse> claimJob(@RequestHeader("X-User-Id") UUID userId,
                                                       @PathVariable UUID jobId) {
        var worker = workerService.getByUserId(userId);
        return ResponseEntity.ok(AssignmentResponse.from(assignmentService.claimJob(jobId, worker.getId())));
    }

    @PatchMapping("/assignments/{id}/respond")
    @Transactional
    public ResponseEntity<AssignmentResponse> respond(@RequestHeader("X-User-Id") UUID userId,
                                                      @PathVariable UUID id,
                                                      @RequestBody RespondRequest request) {
        var worker = workerService.getByUserId(userId);
        return ResponseEntity.ok(AssignmentResponse.from(
                assignmentService.respondAsWorker(id, worker.getId(), request.status())));
    }
}
