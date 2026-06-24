package com.crewhub.api.service;

import com.crewhub.api.enums.AssignmentStatus;
import com.crewhub.api.repository.AssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssignmentExpiryService {

    private final AssignmentRepository assignmentRepo;

    @Scheduled(fixedRate = 60_000) // runs every minute
    @Transactional
    public void expireStaleAssignments() {
        var expired = assignmentRepo.findByStatusAndExpiresAtBefore(AssignmentStatus.PENDING, Instant.now());
        for (var assignment : expired) {
            assignment.setStatus(AssignmentStatus.EXPIRED);
            assignmentRepo.save(assignment);
            log.info("Expired assignment {} for worker {}", assignment.getId(), assignment.getWorker().getId());
        }
    }
}
