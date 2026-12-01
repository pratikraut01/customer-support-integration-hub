package com.saas.integration.repository;

import com.saas.integration.model.DeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, Long> {
    List<DeliveryAttempt> findByJobIdOrderByAttemptNumberDesc(Long jobId);
}
