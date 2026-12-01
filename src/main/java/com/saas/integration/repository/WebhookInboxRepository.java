package com.saas.integration.repository;

import com.saas.integration.model.WebhookInbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface WebhookInboxRepository extends JpaRepository<WebhookInbox, Long> {
    Optional<WebhookInbox> findByEventId(String eventId);
}
