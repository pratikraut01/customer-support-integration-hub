package com.saas.integration.controller;

import com.saas.integration.dto.EscalationRequest;
import com.saas.integration.dto.IntegrationJobResponse;
import com.saas.integration.model.IntegrationJob;
import com.saas.integration.service.EscalationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/support-cases")
@RequiredArgsConstructor
public class EscalationController {

    private final EscalationService escalationService;

    @PostMapping("/{id}/escalations")
    public ResponseEntity<IntegrationJobResponse> escalate(
            @PathVariable String id,
            @Valid @RequestBody EscalationRequest request,
            @RequestHeader(value = "X-Agent-Role", defaultValue = "AGENT") String agentRole) {

        request.setCaseId(id);
        IntegrationJob job = escalationService.escalate(request, agentRole);

        IntegrationJobResponse resp = new IntegrationJobResponse();
        resp.setId(job.getId());
        resp.setCorrelationKey(job.getCorrelationKey());
        resp.setStatus(job.getStatus().name());
        resp.setSourceCaseId(job.getSourceCaseId());
        resp.setTargetIssueId(job.getTargetIssueId());
        resp.setAttemptCount(job.getAttemptCount());
        resp.setLastError(job.getLastError());
        resp.setCreatedAt(job.getCreatedAt());
        resp.setUpdatedAt(job.getUpdatedAt());

        return ResponseEntity.accepted().body(resp);
    }
}
