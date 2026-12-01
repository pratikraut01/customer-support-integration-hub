package com.saas.integration.provider;

public interface SupportProvider {
    void updateCaseStatus(String caseId, String status, String progressNote, String sourceEventId);
    String getCaseStatus(String caseId);
}
