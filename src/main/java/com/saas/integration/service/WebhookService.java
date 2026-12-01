package com.saas.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.integration.dto.EngineeringWebhookEvent;
import com.saas.integration.model.CaseLink;
import com.saas.integration.model.WebhookInbox;
import com.saas.integration.provider.SupportProvider;
import com.saas.integration.repository.CaseLinkRepository;
import com.saas.integration.repository.WebhookInboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final WebhookInboxRepository inboxRepository;
    private final CaseLinkRepository caseLinkRepository;
    private final StatusMappingService statusMappingService;
    private final SupportProvider supportProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${integration.engineering.webhook-secret}")
    private String webhookSecret;

    public boolean verifySignature(String payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec key = new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(key);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String computed = Base64.getEncoder().encodeToString(hash);
            return computed.equals(signature);
        } catch (Exception e) {
            log.error("Signature verification failed", e);
            return false;
        }
    }

    @Transactional
    public void processInboundEvent(String rawPayload, String signature) {
        if (!verifySignature(rawPayload, signature)) {
            throw new SecurityException("Invalid webhook signature");
        }

        EngineeringWebhookEvent event;
        try {
            event = objectMapper.readValue(rawPayload, EngineeringWebhookEvent.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid payload", e);
        }

        // Duplicate protection via eventId
        if (inboxRepository.findByEventId(event.getEventId()).isPresent()) {
            log.info("Duplicate event ignored: {}", event.getEventId());
            return;
        }

        WebhookInbox inbox = new WebhookInbox();
        inbox.setEventId(event.getEventId());
        inbox.setEventType(event.getEventType());
        inbox.setPayload(rawPayload);
        inbox.setSignature(signature);
        inbox = inboxRepository.save(inbox);

        try {
            applyStatusUpdate(event);
            inbox.setProcessed(true);
            inbox.setProcessedAt(Instant.now());
        } catch (Exception e) {
            inbox.setProcessingError(e.getMessage());
            log.error("Failed to process event {}", event.getEventId(), e);
        }
        inboxRepository.save(inbox);
    }

    private void applyStatusUpdate(EngineeringWebhookEvent event) {
        Optional<CaseLink> linkOpt = caseLinkRepository.findByTargetIssueIdAndTargetSystem(event.getIssueId(), "ENGINEERING");
        if (linkOpt.isEmpty() && event.getCorrelationKey() != null) {
            linkOpt = caseLinkRepository.findByCorrelationKey(event.getCorrelationKey());
        }
        if (linkOpt.isEmpty()) {
            throw new IllegalStateException("No case link found for issue " + event.getIssueId());
        }

        CaseLink link = linkOpt.get();
        Optional<String> supportStatus = statusMappingService.mapToSupportStatus(event.getStatus());
        if (supportStatus.isEmpty()) {
            log.warn("No mapping for engineering status: {}", event.getStatus());
            return;
        }

        // Prevent update loops: only update if status actually changed and we own the field
        if (!supportStatus.get().equals(link.getLastSupportStatus())) {
            supportProvider.updateCaseStatus(
                    link.getSourceCaseId(),
                    supportStatus.get(),
                    event.getProgressNote(),
                    event.getEventId()
            );
            link.setLastEngineeringStatus(event.getStatus());
            link.setLastSupportStatus(supportStatus.get());
            link.setUpdatedAt(Instant.now());
            caseLinkRepository.save(link);
            log.info("Updated support case {} to status {} from event {}", link.getSourceCaseId(), supportStatus.get(), event.getEventId());
        }
    }
}
