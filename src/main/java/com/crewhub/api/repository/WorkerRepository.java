package com.crewhub.api.repository;

import com.crewhub.api.entity.Worker;
import com.crewhub.api.enums.WorkerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkerRepository extends JpaRepository<Worker, UUID> {
    List<Worker> findByAgencyIdAndStatus(UUID agencyId, WorkerStatus status);
    List<Worker> findByAgencyId(UUID agencyId);
    Optional<Worker> findByUserId(UUID userId);
}
