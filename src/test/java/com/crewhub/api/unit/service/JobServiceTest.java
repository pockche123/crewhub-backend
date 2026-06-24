package com.crewhub.api.unit.service;

import com.crewhub.api.entity.Job;
import com.crewhub.api.enums.AssignmentMode;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.repository.JobRepository;
import com.crewhub.api.service.JobService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock JobRepository jobRepo;
    @InjectMocks JobService jobService;

    @Test
    void create_savesAndReturnsJob() {
        Job job = new Job();
        when(jobRepo.save(any(Job.class))).thenReturn(job);

        Job result = jobService.create(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Title", "Desc", List.of("skill"), LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(17, 0), BigDecimal.TEN, 2, AssignmentMode.DIRECT);

        assertNotNull(result);
        verify(jobRepo).save(any(Job.class));
    }

    @Test
    void listByAgency_returnsList() {
        UUID agencyId = UUID.randomUUID();
        when(jobRepo.findByAgencyId(agencyId)).thenReturn(List.of(new Job()));

        assertEquals(1, jobService.listByAgency(agencyId).size());
    }

    @Test
    void listByStatus_returnsList() {
        UUID agencyId = UUID.randomUUID();
        when(jobRepo.findByAgencyIdAndStatus(agencyId, JobStatus.OPEN)).thenReturn(List.of(new Job()));

        assertEquals(1, jobService.listByStatus(agencyId, JobStatus.OPEN).size());
    }

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        when(jobRepo.findById(id)).thenReturn(Optional.of(job));

        assertEquals(job, jobService.getById(id));
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(jobRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> jobService.getById(id));
    }

    @Test
    void updateStatus_updatesAndSaves() {
        UUID id = UUID.randomUUID();
        Job job = new Job();
        job.setStatus(JobStatus.OPEN);
        when(jobRepo.findById(id)).thenReturn(Optional.of(job));
        when(jobRepo.save(job)).thenReturn(job);

        Job result = jobService.updateStatus(id, JobStatus.ASSIGNED);

        assertEquals(JobStatus.ASSIGNED, result.getStatus());
        verify(jobRepo).save(job);
    }
}
