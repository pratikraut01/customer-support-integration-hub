package com.saas.integration.repository;

import com.saas.integration.model.StatusMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StatusMappingRepository extends JpaRepository<StatusMapping, Long> {
    Optional<StatusMapping> findByEngineeringStatusAndActiveTrue(String engineeringStatus);
}
