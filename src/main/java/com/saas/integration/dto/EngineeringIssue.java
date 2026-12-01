package com.saas.integration.dto;

import lombok.Data;

@Data
public class EngineeringIssue {
    private String id;
    private String title;
    private String description;
    private String status;
    private String correlationKey;
    private String externalReference;
}
