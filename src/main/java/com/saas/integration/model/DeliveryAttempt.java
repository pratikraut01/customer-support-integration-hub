package com.saas.integration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "delivery_attempt")
@Data
@NoArgsConstructor
public class DeliveryAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long jobId;
    private int attemptNumber;
    private String endpoint;
    private boolean success;
    private String errorMessage;
    private Instant attemptedAt = Instant.now();
}
