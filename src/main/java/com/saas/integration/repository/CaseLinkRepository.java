package com.saas.integration.repository;

import com.saas.integration.model.CaseLink;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CaseLinkRepository extends JpaRepository<CaseLink, Long> {
    Optional<CaseLink> findBySourceCaseIdAndSourceSystem(String sourceCaseId, String sourceSystem);
    Optional<CaseLink> findByCorrelationKey(String correlationKey);
    Optional<CaseLink> findByTargetIssueIdAndTargetSystem(String targetIssueId, String targetSystem);
}
