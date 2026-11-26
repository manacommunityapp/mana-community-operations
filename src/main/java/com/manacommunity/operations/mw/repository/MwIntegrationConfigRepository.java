package com.manacommunity.operations.mw.repository;

import com.manacommunity.operations.mw.entity.MwIntegrationConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MwIntegrationConfigRepository extends JpaRepository<MwIntegrationConfig, Long> {
    Optional<MwIntegrationConfig> findByOrganizationId(Long orgId);
}
