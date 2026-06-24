package com.crewhub.api.repository;

import com.crewhub.api.entity.BlockedPeriod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BlockedPeriodRepository extends JpaRepository<BlockedPeriod, UUID> {
    List<BlockedPeriod> findByWorkerId(UUID workerId);

    @Query("SELECT bp.worker.id FROM BlockedPeriod bp WHERE bp.startDate <= :date AND bp.endDate >= :date")
    List<UUID> findBlockedWorkerIdsOnDate(LocalDate date);
}
