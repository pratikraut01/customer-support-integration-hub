package com.saas.integration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "integration_job")
@Data
@NoArgsConstructor
public class IntegrationJob {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String jobType; // ESCALATION, STATUS_SYNC

    @Column(nullable = false, unique = true)
    private String correlationKey;

    private String sourceCaseId;
    private String targetIssueId;

    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.PENDING;

    private int attemptCount = 0;
    private String lastError;
    private String payload;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();
    private Instant nextRetryAt;

    public enum JobStatus {
        PENDING, IN_PROGRESS, COMPLETED, FAILED, NEEDS_REVIEW
    }
}
