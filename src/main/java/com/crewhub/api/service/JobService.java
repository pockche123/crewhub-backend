package com.crewhub.api.service;

import com.crewhub.api.entity.*;
import com.crewhub.api.enums.AssignmentMode;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.dto.AssignmentNotification;
import com.crewhub.api.repository.AgencyRepository;
import com.crewhub.api.repository.ClientRepository;
import com.crewhub.api.repository.JobRepository;
import com.crewhub.api.repository.SiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepo;
    private final AgencyRepository agencyRepo;
    private final ClientRepository clientRepo;
    private final SiteRepository siteRepo;
    private final WorkerService workerService;
    private final NotificationService notificationService;

    @Transactional
    public Job create(UUID agencyId, UUID clientId, UUID siteId, String title, String description,
                      List<String> requiredSkills, LocalDate scheduledDate, LocalTime startTime,
                      LocalTime endTime, BigDecimal pay, int slotsNeeded, AssignmentMode mode) {
        var job = new Job();
        job.setAgency(agencyRepo.getReferenceById(agencyId));
        job.setClient(clientRepo.getReferenceById(clientId));
        if (siteId != null) job.setSite(siteRepo.getReferenceById(siteId));
        job.setTitle(title);
        job.setDescription(description);
        job.setRequiredSkills(requiredSkills);
        job.setScheduledDate(scheduledDate);
        job.setStartTime(startTime);
        job.setEndTime(endTime);
        job.setPay(pay);
        job.setSlotsNeeded(slotsNeeded);
        job.setAssignmentMode(mode != null ? mode : AssignmentMode.FIRST_CLAIM);
        job.setStatus(JobStatus.OPEN);
        var saved = jobRepo.save(job);

        if (saved.getAssignmentMode() == AssignmentMode.FIRST_CLAIM) {
            broadcastToEligibleWorkers(agencyId, saved);
        }

        return saved;
    }

    private void broadcastToEligibleWorkers(UUID agencyId, Job job) {
        var available = workerService.findAvailable(agencyId, job.getScheduledDate());
        var expiresAt = Instant.now().plus(30, ChronoUnit.MINUTES);
        var notification = new AssignmentNotification(null, job.getId(), job.getTitle(),
                job.getScheduledDate(), job.getStartTime(), job.getEndTime(), job.getPay(), expiresAt);

        for (var worker : available) {
            notificationService.notifyWorker(worker.getId(), notification);
        }
    }

    public List<Job> listByAgency(UUID agencyId) {
        return jobRepo.findByAgencyId(agencyId);
    }

    public List<Job> listByStatus(UUID agencyId, JobStatus status) {
        return jobRepo.findByAgencyIdAndStatus(agencyId, status);
    }

    public Job getById(UUID id) {
        return jobRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Job not found"));
    }

    public Job updateStatus(UUID id, JobStatus status) {
        var job = getById(id);
        job.setStatus(status);
        return jobRepo.save(job);
    }
}
