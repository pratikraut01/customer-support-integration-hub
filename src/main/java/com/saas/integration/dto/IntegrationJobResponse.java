package com.saas.integration.dto;

import lombok.Data;
import java.time.Instant;

@Data
public class IntegrationJobResponse {
    private Long id;
    private String correlationKey;
    private String status;
    private String sourceCaseId;
    private String targetIssueId;
    private int attemptCount;
    private String lastError;
    private Instant createdAt;
    private Instant updatedAt;
}
