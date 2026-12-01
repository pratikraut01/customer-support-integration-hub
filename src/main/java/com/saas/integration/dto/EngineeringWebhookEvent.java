package com.saas.integration.dto;

import lombok.Data;

@Data
public class EngineeringWebhookEvent {
    private String eventId;
    private String eventType;
    private String issueId;
    private String status;
    private String progressNote;
    private String correlationKey;
    private long timestamp;
}
