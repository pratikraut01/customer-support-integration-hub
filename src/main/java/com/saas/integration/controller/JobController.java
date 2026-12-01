package com.saas.integration.controller;

import com.saas.integration.dto.IntegrationJobResponse;
import com.saas.integration.model.IntegrationJob;
import com.saas.integration.repository.IntegrationJobRepository;
import com.saas.integration.service.EscalationService;
import com.saas.integration.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/integration-jobs")
@RequiredArgsConstructor
public class JobController {

    private final EscalationService escalationService;
    private final IntegrationJobRepository jobRepository;
    private final PermissionService permissionService;

    @GetMapping("/{id}")
    public ResponseEntity<IntegrationJobResponse> getJob(@PathVariable Long id) {
        return escalationService.getJob(id)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<?> retry(@PathVariable Long id,
                                   @RequestHeader(value = "X-Agent-Role", defaultValue = "OPERATOR") String role) {
        permissionService.checkOperatorPermission(role);
        IntegrationJob job = jobRepository.findById(id).orElseThrow();
        if (job.getStatus() != IntegrationJob.JobStatus.NEEDS_REVIEW && job.getStatus() != IntegrationJob.JobStatus.FAILED) {
            return ResponseEntity.badRequest().body(Map.of("error", "Job not in retryable state"));
        }
        job.setStatus(IntegrationJob.JobStatus.PENDING);
        job.setLastError(null);
        jobRepository.save(job);
        // In a full implementation a scheduler would pick this up
        return ResponseEntity.ok(Map.of("message", "Job marked for retry", "jobId", id));
    }

    private IntegrationJobResponse toResponse(IntegrationJob job) {
        IntegrationJobResponse r = new IntegrationJobResponse();
        r.setId(job.getId());
        r.setCorrelationKey(job.getCorrelationKey());
        r.setStatus(job.getStatus().name());
        r.setSourceCaseId(job.getSourceCaseId());
        r.setTargetIssueId(job.getTargetIssueId());
        r.setAttemptCount(job.getAttemptCount());
        r.setLastError(job.getLastError());
        r.setCreatedAt(job.getCreatedAt());
        r.setUpdatedAt(job.getUpdatedAt());
        return r;
    }
}
