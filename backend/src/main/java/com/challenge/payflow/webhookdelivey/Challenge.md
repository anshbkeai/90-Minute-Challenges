# Backend Challenge: Build a Reliable Webhook Delivery Engine

**Level:** Intermediate  
**Timebox:** 90 minutes for the core; stretch goals are optional  
**Suggested stack:** Java 21+, Spring Boot, JUnit 5, Mockito  
**Storage:** In-memory repositories are acceptable for the core challenge

## The Problem

A SaaS platform needs to notify customer systems when something happens in its product—for example, when an order is shipped, a user is created, or an invoice is finalized.

Build the backend core of a webhook delivery engine. It should:

1. Accept an event.
2. Find the subscriptions that should receive it.
3. Create delivery jobs.
4. Attempt delivery.

Remote endpoints can fail, time out, or return errors, so the system must track attempts and support safe retries.

> Do not build a UI, real HTTP server, database schema, or full distributed queue. Keep the challenge focused on domain modeling, correctness, testability, and failure handling.

## Core Requirements

### 1. Register Webhook Subscriptions

A subscription contains:

- `subscriptionId`
- `customerId`
- `endpointUrl`
- A set of subscribed event types
- Whether the subscription is active
- A signing secret—use a test secret; secret management is out of scope

Support:

- Creating a subscription
- Disabling a subscription
- Re-enabling a subscription

Validate required fields and reject an empty event-type set.

### 2. Accept and Persist an Event

An event contains:

- `eventId`
- `eventType`
- `payload`
- Creation timestamp

When an event is accepted:

- Find every active subscription subscribed to the event type.
- Create one delivery record for each matching subscription.

Idempotency rules:

- Submitting the same `eventId` twice must not create duplicate deliveries.
- Reusing an event ID with different event content must return a conflict instead of replacing the original event.

### 3. Attempt Delivery Through an Abstraction

Define an interface such as `WebhookTransport` so the domain or service layer does not depend on a real HTTP client.

The fake transport should support outcomes such as:

- Success: 2xx
- Retryable failure: 5xx or timeout
- Permanent failure: 4xx, except 429
- Rate limited: 429

Every delivery attempt should record:

- Attempt number
- Time attempted
- Outcome/status
- A short error description, when applicable

### 4. Model Delivery State Explicitly

Use clear states, for example:

- `PENDING`
- `DELIVERED`
- `RETRY_SCHEDULED`
- `FAILED_PERMANENTLY`

Define legal transitions and reject invalid ones.

- A successful delivery must not be retried.
- A permanently failed delivery must not be retried automatically.

### 5. Implement a Retry Policy

Implement a small, configurable retry policy:

- Retry timeouts, 5xx responses, and 429 responses.
- Do not retry ordinary 4xx responses.
- Use exponential backoff with a maximum delay.
- Stop after a configurable maximum number of attempts.

Make the retry decision and `nextAttemptAt` timestamp deterministic and unit-testable:

- Inject a `Clock`, or
- Pass the current time into the policy.

Do not call the system clock directly throughout the implementation.

### 6. Ensure Safe Processing Under Concurrency

Two workers may try to process the same pending delivery at the same time.

The in-memory implementation must ensure that the delivery is sent only once concurrently. You may use:

- A lock
- An atomic claim operation
- Another justified approach

Explain what would need to change with a real database or distributed queue.

### 7. Sign the Outgoing Payload

Create an interface or small component that signs the event payload with HMAC-SHA256 using the subscription's signing secret.

The transport should receive:

- The payload as a separate value
- The signature as a separate value

Add a test proving that changing the payload changes the signature.

> Do not log the signing secret.

## Suggested Domain Model

Keep the model small. You might use:

- `WebhookSubscription`
- `WebhookEvent`
- `WebhookDelivery`
- `DeliveryAttempt`
- `DeliveryStatus`
- `DeliveryOutcome`
- `RetryPolicy`
- `WebhookTransport`
- `WebhookSignatureService`

These names are suggestions rather than requirements.

Avoid creating an interface for every class solely to demonstrate SOLID. Add abstractions only where they improve testing or decoupling.

## Suggested API Surface

The HTTP layer is optional. Expose plain Java services first if that is faster.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/subscriptions` | Create a subscription |
| `POST` | `/events` | Accept an event |
| `POST` | `/deliveries/{deliveryId}/attempt` | Attempt delivery manually |
| `GET` | `/deliveries/{deliveryId}` | Retrieve delivery state and attempts |

## 90-Minute Plan

| Time | Goal |
|---|---|
| 0–10 min | Identify invariants and sketch the domain model |
| 10–25 min | Implement subscriptions, events, statuses, and validation |
| 25–40 min | Implement event fan-out and duplicate-event protection |
| 40–55 min | Implement transport abstraction, attempts, and outcome handling |
| 55–70 min | Add retry policy and deterministic backoff tests |
| 70–82 min | Add concurrency protection and HMAC signature tests |
| 82–90 min | Review edge cases, simplify abstractions, and explain trade-offs |

If time runs out, prioritize:

1. Correct state transitions
2. Duplicate protection
3. Failure-path tests

## Acceptance Checklist

- [ ] An event creates deliveries only for active subscriptions that match its event type.
- [ ] Re-submitting the same event ID and content twice does not duplicate deliveries.
- [ ] Reusing an event ID with different content is rejected.
- [ ] Every attempt is recorded, including failures.
- [ ] Success transitions to `DELIVERED` and cannot be retried.
- [ ] Ordinary 4xx responses fail permanently.
- [ ] Timeouts, 5xx responses, and 429 responses follow the retry policy.
- [ ] Retry scheduling is deterministic and tested.
- [ ] Attempts stop at the configured maximum.
- [ ] Two concurrent workers cannot claim the same delivery in the in-memory design.
- [ ] The signature is computed from the payload and secret.
- [ ] The signing secret is never logged.
- [ ] Unit tests cover success, retryable failure, permanent failure, duplicate events, and concurrency.

## Design Review Questions

1. Which invariants belong in the domain model, and which belong in the application service?
2. Why is `WebhookTransport` an interface? What should a test replace it with?
3. Would you model delivery status with an enum and transition method, or separate state classes? Why?
4. How would you guarantee duplicate protection if two application instances receive the same event concurrently?
5. Why is in-memory locking insufficient across multiple JVMs?
6. What happens if the remote endpoint processes the webhook but the client times out before receiving the response?
7. How would you prevent a retry from causing duplicate effects in the receiving system?
8. What should happen if a subscription is disabled after an event is accepted but before its delivery occurs?
9. Should a payload be snapshotted when the event is accepted, or rebuilt at delivery time?
10. How would you observe and debug a delivery without logging sensitive payloads?

## Concepts Exercised

- **SOLID:** Dependency inversion around transport and focused retry/signature components
- **State modeling:** Explicit delivery transitions and terminal states
- **Strategy:** Configurable retry policy and transport outcomes
- **Repository pattern:** Persistence boundaries without a required database
- **Adapter:** A fake transport now and an HTTP implementation later
- **Concurrency:** Safely claiming work and reasoning about duplicate execution
- **Correctness:** Idempotency and deterministic retry behavior
- **Security basics:** HMAC-SHA256 signatures and secret handling

Patterns are tools, not checklist items. Do not add state class hierarchies, factories, or generic frameworks unless they make the implementation easier to reason about.

## Optional Stretch Goals

1. Add a dead-letter view for deliveries that exhaust retries.
2. Add manual redelivery with an audit record.
3. Add per-subscription rate limits.
4. Add delivery ordering per subscription.
5. Add an outbox design note explaining how event creation and delivery-job creation remain consistent.
6. Replace the in-memory claim operation with a database-backed atomic claim and explain the query or locking strategy.
7. Add a circuit breaker so a failing endpoint is temporarily paused.

## Definition of Done

At the end, you should be able to:

- Explain the main invariants.
- Demonstrate the success and failure-path tests.
- Justify implementation trade-offs.

A small, well-tested implementation is better than a large architecture with unimplemented abstractions.