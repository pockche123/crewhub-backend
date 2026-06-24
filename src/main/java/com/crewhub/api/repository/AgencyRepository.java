package com.crewhub.api.repository;

import com.crewhub.api.entity.Agency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AgencyRepository extends JpaRepository<Agency, UUID> {
}
