package com.saas.integration.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EscalationRequest {
    @NotBlank
    private String caseId;
    private String title;
    private String description;
    private String priority;
    private String agentId;
}
