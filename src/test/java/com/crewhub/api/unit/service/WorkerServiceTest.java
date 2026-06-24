package com.crewhub.api.unit.service;

import com.crewhub.api.entity.Worker;
import com.crewhub.api.enums.WorkerStatus;
import com.crewhub.api.repository.AssignmentRepository;
import com.crewhub.api.repository.BlockedPeriodRepository;
import com.crewhub.api.repository.UserRepository;
import com.crewhub.api.repository.WorkerRepository;
import com.crewhub.api.service.WorkerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WorkerServiceTest {

    @Mock WorkerRepository workerRepo;
    @Mock BlockedPeriodRepository blockedPeriodRepo;
    @Mock AssignmentRepository assignmentRepo;
    @Mock UserRepository userRepo;
    @Mock org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    @InjectMocks WorkerService workerService;

    @Test
    void create_savesAndReturnsWorker() {
        UUID agencyId = UUID.randomUUID();
        Worker worker = new Worker();
        when(workerRepo.save(any(Worker.class))).thenReturn(worker);

        Worker result = workerService.create(agencyId, "John", "123", "john@test.com", List.of("driving"), "password123");

        assertNotNull(result);
        verify(workerRepo).save(any(Worker.class));
    }

    @Test
    void listByAgency_returnsList() {
        UUID agencyId = UUID.randomUUID();
        List<Worker> workers = List.of(new Worker(), new Worker());
        when(workerRepo.findByAgencyId(agencyId)).thenReturn(workers);

        List<Worker> result = workerService.listByAgency(agencyId);

        assertEquals(2, result.size());
    }

    @Test
    void findAvailable_filtersBlockedAndAssigned() {
        UUID agencyId = UUID.randomUUID();
        LocalDate date = LocalDate.now();
        UUID w1Id = UUID.randomUUID(), w2Id = UUID.randomUUID(), w3Id = UUID.randomUUID();

        Worker w1 = new Worker(); w1.setId(w1Id);
        Worker w2 = new Worker(); w2.setId(w2Id);
        Worker w3 = new Worker(); w3.setId(w3Id);

        when(workerRepo.findByAgencyIdAndStatus(agencyId, WorkerStatus.ACTIVE)).thenReturn(List.of(w1, w2, w3));
        when(blockedPeriodRepo.findBlockedWorkerIdsOnDate(date)).thenReturn(List.of(w1Id));
        when(assignmentRepo.findAssignedWorkerIdsOnDate(date)).thenReturn(List.of(w2Id));

        List<Worker> result = workerService.findAvailable(agencyId, date);

        assertEquals(1, result.size());
        assertEquals(w3Id, result.get(0).getId());
    }

    @Test
    void getById_found() {
        UUID id = UUID.randomUUID();
        Worker worker = new Worker();
        when(workerRepo.findById(id)).thenReturn(Optional.of(worker));

        assertEquals(worker, workerService.getById(id));
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(workerRepo.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> workerService.getById(id));
    }
}
