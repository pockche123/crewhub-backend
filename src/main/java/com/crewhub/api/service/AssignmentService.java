package com.crewhub.api.service;

import com.crewhub.api.entity.*;
import com.crewhub.api.enums.AssignmentStatus;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.dto.AssignmentNotification;
import com.crewhub.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepo;
    private final JobRepository jobRepo;
    private final AgencyRepository agencyRepo;
    private final WorkerRepository workerRepo;
    private final UserRepository userRepo;
    private final NotificationService notificationService;

    @Transactional
    public Assignment assign(UUID agencyId, UUID jobId, UUID workerId, UUID assignedByUserId) {
        var assignment = new Assignment();
        assignment.setAgency(agencyRepo.getReferenceById(agencyId));
        assignment.setJob(jobRepo.getReferenceById(jobId));
        assignment.setWorker(workerRepo.getReferenceById(workerId));
        assignment.setAssignedBy(userRepo.getReferenceById(assignedByUserId));
        assignment.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));

        var saved = assignmentRepo.save(assignment);

        // Job → PENDING_ACCEPTANCE (admin assigned, waiting for worker to confirm)
        var fullJob = jobRepo.findById(jobId).orElseThrow();
        if (fullJob.getStatus() == JobStatus.OPEN) {
            fullJob.setStatus(JobStatus.PENDING_ACCEPTANCE);
            jobRepo.save(fullJob);
        }

        // Notify worker via WebSocket
        var notification = new AssignmentNotification(saved.getId(), jobId, fullJob.getTitle(),
                fullJob.getScheduledDate(), fullJob.getStartTime(), fullJob.getEndTime(),
                fullJob.getPay(), saved.getExpiresAt());
        notificationService.notifyWorker(workerId, notification);

        return saved;
    }

    @Transactional
    public Assignment respond(UUID assignmentId, AssignmentStatus response) {
        if (response != AssignmentStatus.ACCEPTED && response != AssignmentStatus.DECLINED) {
            throw new IllegalArgumentException("Response must be ACCEPTED or DECLINED");
        }
        var assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        assignment.setStatus(response);
        return assignmentRepo.save(assignment);
    }

    @Transactional
    public Assignment respondAsWorker(UUID assignmentId, UUID workerId, AssignmentStatus response) {
        var assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
        if (!assignment.getWorker().getId().equals(workerId)) {
            throw new IllegalArgumentException("Assignment does not belong to this worker");
        }
        if (assignment.getStatus() != AssignmentStatus.PENDING) {
            throw new IllegalArgumentException("Assignment is no longer pending");
        }
        if (assignment.getExpiresAt() != null && Instant.now().isAfter(assignment.getExpiresAt())) {
            assignment.setStatus(AssignmentStatus.EXPIRED);
            assignmentRepo.save(assignment);
            throw new IllegalArgumentException("Assignment has expired");
        }
        if (response != AssignmentStatus.ACCEPTED && response != AssignmentStatus.DECLINED) {
            throw new IllegalArgumentException("Response must be ACCEPTED or DECLINED");
        }
        assignment.setStatus(response);
        var saved = assignmentRepo.save(assignment);

        var job = assignment.getJob();
        if (response == AssignmentStatus.ACCEPTED) {
            // Check if all slots are now accepted → ASSIGNED
            var acceptedCount = assignmentRepo.countByJobIdAndStatusIn(job.getId(),
                    List.of(AssignmentStatus.ACCEPTED));
            if (acceptedCount >= job.getSlotsNeeded()) {
                job.setStatus(JobStatus.ASSIGNED);
                jobRepo.save(job);
            }
        } else if (response == AssignmentStatus.DECLINED) {
            // Revert to OPEN so admin can pick someone else
            job.setStatus(JobStatus.OPEN);
            jobRepo.save(job);
        }

        return saved;
    }

    @Transactional
    public Assignment claimJob(UUID jobId, UUID workerId) {
        var job = jobRepo.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException("Job is no longer available");
        }

        var claimedCount = assignmentRepo.countByJobIdAndStatusIn(jobId, List.of(AssignmentStatus.ACCEPTED));
        if (claimedCount >= job.getSlotsNeeded()) {
            throw new IllegalArgumentException("Job is fully claimed");
        }

        var assignment = new Assignment();
        assignment.setAgency(job.getAgency());
        assignment.setJob(job);
        var worker = workerRepo.findById(workerId)
                .orElseThrow(() -> new IllegalArgumentException("Worker not found"));
        assignment.setWorker(worker);
        assignment.setAssignedBy(worker.getUser());
        assignment.setStatus(AssignmentStatus.ACCEPTED);

        var saved = assignmentRepo.save(assignment);

        if (claimedCount + 1 >= job.getSlotsNeeded()) {
            job.setStatus(JobStatus.ASSIGNED);
            jobRepo.save(job);
        }

        return saved;
    }

    public List<Assignment> listByJob(UUID jobId) {
        return assignmentRepo.findByJobId(jobId);
    }

    public List<Assignment> listByWorker(UUID workerId) {
        return assignmentRepo.findByWorkerId(workerId);
    }
}
