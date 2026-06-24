package com.crewhub.api.repository;

import com.crewhub.api.entity.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SiteRepository extends JpaRepository<Site, UUID> {
    List<Site> findByClientId(UUID clientId);
}
