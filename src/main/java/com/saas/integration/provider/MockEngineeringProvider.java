package com.saas.integration.provider;

import com.saas.integration.dto.EngineeringIssue;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local mock of the Engineering Issue Tracker.
 * In real deployments this would be a RestClient calling the external system.
 * Supports idempotency via correlationKey.
 */
@Component
public class MockEngineeringProvider implements EngineeringProvider {

    private final Map<String, EngineeringIssue> issuesById = new ConcurrentHashMap<>();
    private final Map<String, EngineeringIssue> issuesByCorrelation = new ConcurrentHashMap<>();

    @Override
    public EngineeringIssue createIssue(EngineeringIssue request, String idempotencyKey) {
        if (idempotencyKey != null && issuesByCorrelation.containsKey(idempotencyKey)) {
            return issuesByCorrelation.get(idempotencyKey);
        }
        EngineeringIssue created = new EngineeringIssue();
        created.setId("ENG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        created.setTitle(request.getTitle());
        created.setDescription(request.getDescription());
        created.setStatus("OPEN");
        created.setCorrelationKey(idempotencyKey);
        created.setExternalReference(request.getExternalReference());
        issuesById.put(created.getId(), created);
        if (idempotencyKey != null) {
            issuesByCorrelation.put(idempotencyKey, created);
        }
        return created;
    }

    @Override
    public EngineeringIssue lookupByCorrelationKey(String correlationKey) {
        return issuesByCorrelation.get(correlationKey);
    }

    @Override
    public EngineeringIssue getIssue(String issueId) {
        return issuesById.get(issueId);
    }
}
