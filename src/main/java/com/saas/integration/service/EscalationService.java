package com.saas.integration.service;

import com.saas.integration.dto.EngineeringIssue;
import com.saas.integration.dto.EscalationRequest;
import com.saas.integration.model.CaseLink;
import com.saas.integration.model.IntegrationJob;
import com.saas.integration.provider.EngineeringProvider;
import com.saas.integration.repository.CaseLinkRepository;
import com.saas.integration.repository.IntegrationJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EscalationService {

    private final CaseLinkRepository caseLinkRepository;
    private final IntegrationJobRepository jobRepository;
    private final EngineeringProvider engineeringProvider;
    private final PermissionService permissionService;

    @Transactional
    public IntegrationJob escalate(EscalationRequest request, String agentRole) {
        permissionService.checkEscalatePermission(agentRole);

        String correlationKey = "ESC-" + request.getCaseId() + "-" + UUID.randomUUID().toString().substring(0, 8);

        // Idempotency / duplicate protection
        Optional<CaseLink> existing = caseLinkRepository.findBySourceCaseIdAndSourceSystem(request.getCaseId(), "SUPPORT");
        if (existing.isPresent()) {
            log.info("Case {} already linked, returning existing job", request.getCaseId());
            return jobRepository.findByCorrelationKey(existing.get().getCorrelationKey())
                    .orElseThrow(() -> new IllegalStateException("Link exists but job missing"));
        }

        Optional<IntegrationJob> existingJob = jobRepository.findByCorrelationKey(correlationKey);
        if (existingJob.isPresent()) {
            return existingJob.get();
        }

        // Persist job first (persistent job pattern)
        IntegrationJob job = new IntegrationJob();
        job.setJobType("ESCALATION");
        job.setCorrelationKey(correlationKey);
        job.setSourceCaseId(request.getCaseId());
        job.setStatus(IntegrationJob.JobStatus.PENDING);
        job.setPayload(request.getTitle() + " | " + request.getDescription());
        job = jobRepository.save(job);

        // Create case link placeholder
        CaseLink link = new CaseLink();
        link.setSourceCaseId(request.getCaseId());
        link.setCorrelationKey(correlationKey);
        link.setStatus(CaseLink.LinkStatus.PENDING);
        caseLinkRepository.save(link);

        // Process immediately (or could be async)
        processEscalation(job, request);
        return jobRepository.findById(job.getId()).orElse(job);
    }

    private void processEscalation(IntegrationJob job, EscalationRequest request) {
        try {
            job.setStatus(IntegrationJob.JobStatus.IN_PROGRESS);
            job.setAttemptCount(job.getAttemptCount() + 1);
            jobRepository.save(job);

            EngineeringIssue engRequest = new EngineeringIssue();
            engRequest.setTitle(request.getTitle() != null ? request.getTitle() : "Escalated Support Case " + request.getCaseId());
            engRequest.setDescription(request.getDescription());
            engRequest.setExternalReference(request.getCaseId());
            engRequest.setCorrelationKey(job.getCorrelationKey());

            // Use correlation key as idempotency key
            EngineeringIssue created = engineeringProvider.createIssue(engRequest, job.getCorrelationKey());

            // Update link
            CaseLink link = caseLinkRepository.findByCorrelationKey(job.getCorrelationKey()).orElseThrow();
            link.setTargetIssueId(created.getId());
            link.setStatus(CaseLink.LinkStatus.LINKED);
            link.setLastEngineeringStatus(created.getStatus());
            link.setUpdatedAt(Instant.now());
            caseLinkRepository.save(link);

            job.setTargetIssueId(created.getId());
            job.setStatus(IntegrationJob.JobStatus.COMPLETED);
            job.setUpdatedAt(Instant.now());
            jobRepository.save(job);

            log.info("Escalation completed: case {} -> issue {}", request.getCaseId(), created.getId());
        } catch (Exception e) {
            log.error("Escalation failed for case {}", request.getCaseId(), e);
            job.setStatus(IntegrationJob.JobStatus.NEEDS_REVIEW);
            job.setLastError(e.getMessage());
            job.setUpdatedAt(Instant.now());
            jobRepository.save(job);
        }
    }

    public Optional<IntegrationJob> getJob(Long id) {
        return jobRepository.findById(id);
    }
}
