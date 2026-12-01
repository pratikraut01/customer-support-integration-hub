package com.saas.integration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "case_link", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"sourceCaseId", "sourceSystem"}),
    @UniqueConstraint(columnNames = {"targetIssueId", "targetSystem"})
})
@Data
@NoArgsConstructor
public class CaseLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sourceCaseId;

    @Column(nullable = false)
    private String sourceSystem = "SUPPORT";

    private String targetIssueId;

    private String targetSystem = "ENGINEERING";

    @Column(nullable = false, unique = true)
    private String correlationKey;

    @Enumerated(EnumType.STRING)
    private LinkStatus status = LinkStatus.PENDING;

    private String lastEngineeringStatus;
    private String lastSupportStatus;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public enum LinkStatus {
        PENDING, LINKED, NEEDS_REVIEW, CLOSED
    }
}
