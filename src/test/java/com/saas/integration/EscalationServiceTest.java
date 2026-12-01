package com.saas.integration;

import com.saas.integration.dto.EscalationRequest;
import com.saas.integration.model.IntegrationJob;
import com.saas.integration.service.EscalationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EscalationServiceTest {

    @Autowired
    private EscalationService escalationService;

    @Test
    void escalateCreatesLinkedIssueAndPreventsDuplicate() {
        EscalationRequest req = new EscalationRequest();
        req.setCaseId("CASE-TEST-1");
        req.setTitle("Test escalation");
        req.setDescription("Something broken");
        req.setAgentId("agent-1");

        IntegrationJob job1 = escalationService.escalate(req, "AGENT");
        assertThat(job1.getStatus()).isEqualTo(IntegrationJob.JobStatus.COMPLETED);
        assertThat(job1.getTargetIssueId()).startsWith("ENG-");

        IntegrationJob job2 = escalationService.escalate(req, "AGENT");
        assertThat(job2.getId()).isEqualTo(job1.getId());
        assertThat(job2.getCorrelationKey()).isEqualTo(job1.getCorrelationKey());
    }

    @Test
    void rejectsUnauthorizedAgent() {
        EscalationRequest req = new EscalationRequest();
        req.setCaseId("CASE-UNAUTH");
        req.setTitle("Should fail");

        org.junit.jupiter.api.Assertions.assertThrows(SecurityException.class, () ->
                escalationService.escalate(req, "VIEWER"));
    }
}
