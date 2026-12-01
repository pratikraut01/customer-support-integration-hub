package com.saas.integration.provider;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local mock of the Support Case system.
 */
@Component
public class MockSupportProvider implements SupportProvider {

    private final Map<String, String> caseStatuses = new ConcurrentHashMap<>();
    private final Map<String, String> caseNotes = new ConcurrentHashMap<>();

    public void seedCase(String caseId, String initialStatus) {
        caseStatuses.put(caseId, initialStatus);
    }

    @Override
    public void updateCaseStatus(String caseId, String status, String progressNote, String sourceEventId) {
        caseStatuses.put(caseId, status);
        if (progressNote != null) {
            caseNotes.put(caseId, progressNote + " (event:" + sourceEventId + ")");
        }
    }

    @Override
    public String getCaseStatus(String caseId) {
        return caseStatuses.getOrDefault(caseId, "UNKNOWN");
    }

    public String getLastNote(String caseId) {
        return caseNotes.get(caseId);
    }
}
