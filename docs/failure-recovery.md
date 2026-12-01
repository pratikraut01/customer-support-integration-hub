# Failure and Recovery Demonstration

## Scenario: Engineering create call fails transiently

1. Start the app.
2. Temporarily make `MockEngineeringProvider.createIssue` throw an exception (or use WireMock in a full test).
3. Call escalate → job ends in `NEEDS_REVIEW`.
4. Fix the provider.
5. Operator calls `POST /integration-jobs/{id}/retry`.
6. In a production scheduler the job would be reprocessed; for demo, re-call the escalation endpoint with the same caseId (idempotency returns the existing job) or manually trigger process.

## Scenario: Duplicate webhook

1. Send the same signed webhook twice.
2. Second call is accepted but ignored (inbox already has eventId).
3. Support case is updated only once.

## Scenario: Invalid signature

POST without correct HMAC → 401.

## Scenario: Unknown engineering status

Webhook with status "FOOBAR" → no support update (no mapping), event still stored.
