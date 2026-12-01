# Customer Support Integration Hub

A narrow Spring Boot integration that bridges a Support Case system with an Engineering Issue Tracker for a single B2B SaaS company.

## What it does

- **Support → Engineering**: Authorized agents escalate a support case. The hub creates a linked engineering issue using a persistent job and a stable correlation key. Duplicate escalations are prevented.
- **Engineering → Support**: Signed webhooks deliver status changes. The hub maps engineering status into a permitted support status and updates the case (with progress note). Update loops are prevented via event IDs and field ownership.
- **Resilience**: Bounded retries, needs-review status for persistent failures, operator retry endpoint.
- **Idempotency**: Correlation keys + provider lookup for uncertain remote outcomes. Webhook inbox for duplicate event protection.

## Architecture

```
Support Agent
     │
     ▼
POST /support-cases/{id}/escalations
     │
     ▼
EscalationService (permission check)
     │
     ├── persist IntegrationJob
     ├── persist CaseLink
     └── EngineeringProvider.createIssue(idempotencyKey)
              │
              ▼
         CaseLink updated with targetIssueId

Engineering System
     │
     ▼
POST /webhooks/engineering  (X-Signature: HMAC)
     │
     ▼
WebhookInbox (dedupe by eventId)
     │
     ▼
StatusMapping → SupportProvider.updateCaseStatus
```

## Key Tables

- `case_link` – unique source case ↔ target issue, correlation key
- `integration_job` – durable work units
- `webhook_inbox` – durable inbound events
- `status_mapping` – explicit eng → support status rules
- `delivery_attempt` – audit of outbound calls

## Running in IntelliJ IDEA

1. **Clone / Open**
   - File → Open → select the project root (the folder containing `pom.xml`)
   - IntelliJ will detect the Maven project and import it.

2. **JDK**
   - Project Structure → Project SDK → 17 or higher (tested with 17).

3. **Run**
   - Open `IntegrationHubApplication.java`
   - Click the green Run button next to `main`.
   - Or use the Maven tool window: `spring-boot:run`.

4. **H2 Console**
   - http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:integrationhub`
   - User: `sa` / empty password

5. **Swagger UI**
   - http://localhost:8080/swagger-ui.html

## Example Flow

### 1. Escalate a case

```bash
curl -X POST http://localhost:8080/support-cases/CASE-123/escalations \
  -H "Content-Type: application/json" \
  -H "X-Agent-Role: AGENT" \
  -d '{
    "title": "Customer cannot log in",
    "description": "SSO failure after password reset",
    "priority": "HIGH",
    "agentId": "agent-42"
  }'
```

Response contains `correlationKey` and `targetIssueId`.

### 2. Check job

```bash
curl http://localhost:8080/integration-jobs/1
```

### 3. Simulate engineering webhook (signed)

Use the helper in tests or compute HMAC-SHA256 of the payload with the secret `demo-webhook-secret-change-me`.

```bash
# Example payload
PAYLOAD='{"eventId":"evt-001","eventType":"status_changed","issueId":"ENG-XXXX","status":"IN_PROGRESS","progressNote":"Investigating SSO config","correlationKey":"ESC-CASE-123-...","timestamp":1730000000}'

# Compute signature (example with openssl)
echo -n "$PAYLOAD" | openssl dgst -sha256 -hmac "demo-webhook-secret-change-me" -binary | base64
```

Then POST to `/webhooks/engineering` with header `X-Signature: <base64>`.

### 4. Operator retry (if needs review)

```bash
curl -X POST http://localhost:8080/integration-jobs/1/retry \
  -H "X-Agent-Role: OPERATOR"
```

## Tests

```bash
mvn test
```

WireMock is used for provider contract tests. Unit tests cover idempotency, duplicate protection, and status mapping.

## Configuration

See `src/main/resources/application.yml`.

- Change `integration.engineering.webhook-secret` in production.
- The mock providers live in-process so the project runs with zero external dependencies.

## Ownership

- **Support owns**: case status field updates that originate from this hub.
- **Engineering owns**: issue lifecycle.
- Hub never mirrors every field; only the small status + progress note mapping is applied.

## Next steps for production

- Replace `MockEngineeringProvider` / `MockSupportProvider` with real RestClient implementations + Resilience4j.
- Add OAuth/JWT for agent authentication instead of the simple `X-Agent-Role` header.
- Persist DeliveryAttempt on every outbound call.
- Add a scheduler that picks up PENDING/NEEDS_REVIEW jobs.
