package com.crewhub.api.service;

import com.crewhub.api.entity.User;
import com.crewhub.api.entity.Worker;
import com.crewhub.api.enums.Role;
import com.crewhub.api.enums.WorkerStatus;
import com.crewhub.api.repository.AgencyRepository;
import com.crewhub.api.repository.AssignmentRepository;
import com.crewhub.api.repository.BlockedPeriodRepository;
import com.crewhub.api.repository.UserRepository;
import com.crewhub.api.repository.WorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkerService {

    private final WorkerRepository workerRepo;
    private final UserRepository userRepo;
    private final AgencyRepository agencyRepo;
    private final BlockedPeriodRepository blockedPeriodRepo;
    private final AssignmentRepository assignmentRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Worker create(UUID agencyId, String name, String phone, String email, List<String> skills, String password) {
        var agency = agencyRepo.getReferenceById(agencyId);

        var user = new User();
        user.setAgency(agency);
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.WORKER);
        userRepo.save(user);

        var worker = new Worker();
        worker.setAgency(agency);
        worker.setUser(user);
        worker.setName(name);
        worker.setPhone(phone);
        worker.setEmail(email);
        worker.setSkills(skills);
        return workerRepo.save(worker);
    }

    public List<Worker> listByAgency(UUID agencyId) {
        return workerRepo.findByAgencyId(agencyId);
    }

    public List<Worker> findAvailable(UUID agencyId, LocalDate date) {
        var active = workerRepo.findByAgencyIdAndStatus(agencyId, WorkerStatus.ACTIVE);
        var blocked = new HashSet<>(blockedPeriodRepo.findBlockedWorkerIdsOnDate(date));
        var assigned = new HashSet<>(assignmentRepo.findAssignedWorkerIdsOnDate(date));

        return active.stream()
                .filter(w -> !blocked.contains(w.getId()))
                .filter(w -> !assigned.contains(w.getId()))
                .toList();
    }

    public List<Worker> findAvailable(UUID agencyId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        var active = workerRepo.findByAgencyIdAndStatus(agencyId, WorkerStatus.ACTIVE);
        var blocked = new HashSet<>(blockedPeriodRepo.findBlockedWorkerIdsOnDate(date));
        var assigned = new HashSet<>(assignmentRepo.findAssignedWorkerIdsOnDateAndTimeOverlap(date, startTime, endTime));

        return active.stream()
                .filter(w -> !blocked.contains(w.getId()))
                .filter(w -> !assigned.contains(w.getId()))
                .toList();
    }

    public Worker getById(UUID id) {
        return workerRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Worker not found"));
    }

    public Worker getByUserId(UUID userId) {
        return workerRepo.findByUserId(userId).orElseThrow(() -> new IllegalArgumentException("Worker not found"));
    }
}
