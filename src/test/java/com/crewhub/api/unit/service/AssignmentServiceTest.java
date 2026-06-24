package com.crewhub.api.unit.service;

import com.crewhub.api.entity.Assignment;
import com.crewhub.api.entity.Job;
import com.crewhub.api.enums.AssignmentStatus;
import com.crewhub.api.enums.JobStatus;
import com.crewhub.api.repository.AssignmentRepository;
import com.crewhub.api.repository.JobRepository;
import com.crewhub.api.repository.WorkerRepository;
import com.crewhub.api.service.AssignmentService;
import com.crewhub.api.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock AssignmentRepository assignmentRepo;
    @Mock JobRepository jobRepo;
    @Mock WorkerRepository workerRepo;
    @Mock NotificationService notificationService;
    @InjectMocks AssignmentService assignmentService;

    @Test
    void assign_savesAssignment() {
        UUID jobId = UUID.randomUUID();
        Assignment assignment = new Assignment();
        Job job = new Job();
        job.setSlotsNeeded(2);

        when(assignmentRepo.save(any(Assignment.class))).thenReturn(assignment);
        when(assignmentRepo.countByJobIdAndStatusIn(eq(jobId), any())).thenReturn(1L);
        when(jobRepo.findById(jobId)).thenReturn(Optional.of(job));

        Assignment result = assignmentService.assign(UUID.randomUUID(), jobId, UUID.randomUUID(), UUID.randomUUID());

        assertNotNull(result);
        verify(assignmentRepo).save(any(Assignment.class));
        assertEquals(JobStatus.DRAFT, job.getStatus()); // not updated since count < slotsNeeded
    }

    @Test
    void assign_updatesJobStatusWhenSlotsFilled() {
        UUID jobId = UUID.randomUUID();
        Assignment assignment = new Assignment();
        Job job = new Job();
        job.setSlotsNeeded(2);

        when(assignmentRepo.save(any(Assignment.class))).thenReturn(assignment);
        when(assignmentRepo.countByJobIdAndStatusIn(eq(jobId), any())).thenReturn(2L);
        when(jobRepo.findById(jobId)).thenReturn(Optional.of(job));
        when(jobRepo.save(job)).thenReturn(job);

        assignmentService.assign(UUID.randomUUID(), jobId, UUID.randomUUID(), UUID.randomUUID());

        assertEquals(JobStatus.ASSIGNED, job.getStatus());
        verify(jobRepo).save(job);
    }

    @Test
    void respond_accepted() {
        UUID id = UUID.randomUUID();
        Assignment assignment = new Assignment();
        assignment.setStatus(AssignmentStatus.PENDING);
        when(assignmentRepo.findById(id)).thenReturn(Optional.of(assignment));
        when(assignmentRepo.save(assignment)).thenReturn(assignment);

        Assignment result = assignmentService.respond(id, AssignmentStatus.ACCEPTED);

        assertEquals(AssignmentStatus.ACCEPTED, result.getStatus());
    }

    @Test
    void respond_invalidStatus_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> assignmentService.respond(UUID.randomUUID(), AssignmentStatus.PENDING));
    }

    @Test
    void listByJob_returnsList() {
        UUID jobId = UUID.randomUUID();
        when(assignmentRepo.findByJobId(jobId)).thenReturn(List.of(new Assignment()));

        assertEquals(1, assignmentService.listByJob(jobId).size());
    }

    @Test
    void listByWorker_returnsList() {
        UUID workerId = UUID.randomUUID();
        when(assignmentRepo.findByWorkerId(workerId)).thenReturn(List.of(new Assignment()));

        assertEquals(1, assignmentService.listByWorker(workerId).size());
    }
}
