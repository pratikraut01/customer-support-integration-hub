package com.saas.integration.provider;

import com.saas.integration.dto.EngineeringIssue;

public interface EngineeringProvider {
    EngineeringIssue createIssue(EngineeringIssue request, String idempotencyKey);
    EngineeringIssue lookupByCorrelationKey(String correlationKey);
    EngineeringIssue getIssue(String issueId);
}
