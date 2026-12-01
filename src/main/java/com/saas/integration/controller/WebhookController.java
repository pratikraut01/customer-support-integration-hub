package com.saas.integration.controller;

import com.saas.integration.service.WebhookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/engineering")
    public ResponseEntity<?> receiveEngineeringEvent(
            @RequestBody String rawPayload,
            @RequestHeader(value = "X-Signature", required = false) String signature) {

        if (signature == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing X-Signature header"));
        }
        try {
            webhookService.processInboundEvent(rawPayload, signature);
            return ResponseEntity.ok(Map.of("status", "accepted"));
        } catch (SecurityException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
