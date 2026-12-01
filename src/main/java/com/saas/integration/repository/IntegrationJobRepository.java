package com.saas.integration.repository;

import com.saas.integration.model.IntegrationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface IntegrationJobRepository extends JpaRepository<IntegrationJob, Long> {
    Optional<IntegrationJob> findByCorrelationKey(String correlationKey);
    List<IntegrationJob> findByStatusIn(List<IntegrationJob.JobStatus> statuses);
}
