package com.crewhub.api.controller;

import com.crewhub.api.dto.AssignRequest;
import com.crewhub.api.dto.AssignmentResponse;
import com.crewhub.api.dto.RespondRequest;
import com.crewhub.api.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping
    public ResponseEntity<AssignmentResponse> assign(@RequestHeader("X-Agency-Id") UUID agencyId,
                                                     @RequestBody AssignRequest request) {
        var assignment = assignmentService.assign(agencyId, request.jobId(), request.workerId(), request.assignedBy());
        return ResponseEntity.ok(AssignmentResponse.from(assignment));
    }

    @PatchMapping("/{id}/respond")
    public ResponseEntity<AssignmentResponse> respond(@PathVariable UUID id, @RequestBody RespondRequest request) {
        return ResponseEntity.ok(AssignmentResponse.from(assignmentService.respond(id, request.status())));
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<AssignmentResponse>> listByJob(@PathVariable UUID jobId) {
        return ResponseEntity.ok(assignmentService.listByJob(jobId).stream().map(AssignmentResponse::from).toList());
    }

    @GetMapping("/worker/{workerId}")
    public ResponseEntity<List<AssignmentResponse>> listByWorker(@PathVariable UUID workerId) {
        return ResponseEntity.ok(assignmentService.listByWorker(workerId).stream().map(AssignmentResponse::from).toList());
    }
}
