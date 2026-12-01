package com.saas.integration.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Entity
@Table(name = "webhook_inbox")
@Data
@NoArgsConstructor
public class WebhookInbox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    private String source = "ENGINEERING";
    private String eventType;
    private String payload;
    private String signature;

    private boolean processed = false;
    private String processingError;

    private Instant receivedAt = Instant.now();
    private Instant processedAt;
}
