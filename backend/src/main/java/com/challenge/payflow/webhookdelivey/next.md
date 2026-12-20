Webhook Delivery Challenge — Progress & Next Steps
Current snapshot: 20 December 2026
Target: Finish a deliberately small, in-memory webhook delivery engine.
Timebox: One focused 90-minute implementation session from the current state.
Honest assessment: you have started the domain and subscription/event flow, but you have not built the delivery engine yet. Do not confuse having classes with having working behaviour. The next goal is a small end-to-end flow, not production-grade infrastructure.

1. Current progress
Based on the uploaded source files:
Area	Status	What exists / what is missing
Subscription model	Started	WebhookSubscription has customer, endpoint, event types, active flag and secret.
Create subscription	Implemented basically	WebhookSubService.create() creates an ID and stores the subscription in a map.
Enable / disable	Started, currently broken	Methods exist, but use ConcurrentHashMap.contains() rather than containsKey().
Event model	Started	WebhookEvent and WebhookEventRecord exist.
Event fingerprint	Implemented basically	SHA-256 over Jackson-serialized event record, with sorted properties/map entries.
Event duplicate handling	Started, currently incorrect	Same-ID/same-fingerprint and same-ID/different-fingerprint branches exist, but the map key types are inconsistent and the check/insert is not atomic.
Event persistence	In-memory only	WebhookEventService stores events in a ConcurrentHashMap.
Subscription matching	Implemented basically	publishEvent() filters active subscriptions by event type.
Delivery model	Started	WebhookDelivery, DeliveryStatus, DeliveryOutcome, and DeliveryAttempt exist.
Delivery creation	Partially implemented	Delivery objects are constructed, but the resulting list is discarded.
Delivery storage	Not implemented	There is no delivery repository/map retaining created deliveries.
Delivery processing	Not implemented	No processor invokes a transport.
Fake transport	Not implemented	No WebhookTransport abstraction or fake implementation yet.
Attempt recording	Model only	DeliveryAttempt exists; no code records attempts as processing happens.
Retry policy	Not implemented	No retry decision, max-attempt check, or nextAttemptAt calculation.
Delivery lookup API	Not implemented	GET /deliveries/{id} returns null.
Event API	Not implemented	POST /events returns null.
Tests	Not provided in this upload	Add a small set of focused tests after the main flow works.
Current architecture
WebhookController
    |
    +--> WebhookSubService
    |       |
    |       +--> in-memory subscription map
    |
    +--> WebhookEventService
            |
            +--> in-memory event map
            |
            +--> WebhookSubService.publishEvent()
                    |
                    +--> finds matching subscriptions
                    +--> constructs WebhookDelivery objects
                    +--> currently discards the list
The key missing link is persistence and processing of the delivery records.
2. Fix these existing bugs first
Do not add more features until these are fixed.
A. Remove the controller dependency from WebhookSubService
Current code injects WebhookController into WebhookSubService, but the service does not need a controller.
- Remove the WebhookController field.
- Remove its constructor parameter.
- Controllers call services; services should not call controllers.
B. Fix subscription map lookups
ConcurrentHashMap has containsKey(), not contains() for key lookup.

Use containsKey(id) or, better, retrieve once with get(id) and check for null.
C. Fix event map key consistency
The map is declared as:
ConcurrentHashMap<String, WebhookEvent>
But lookup currently passes a UUID, while insertion uses event.getId().toString().

Use one representation consistently. Easiest: convert the incoming UUID to a string once and use that key for every operation.
D. Make event idempotency atomic
The current synchronized block protects only the lookup. Event creation and insertion happen after the lock, so two requests can both pass the check.

Keep the first version simple: make the complete check → compare → insert operation atomic. Do not add distributed locking or database machinery.

Expected behaviour:
- Same ID + same fingerprint → return the original event.
- Same ID + different fingerprint → throw a conflict exception.
- New ID → store and return the new event.
Use a normal application exception such as DuplicateEventException, not RuntimeErrorException(new Error(...)).
E. Fix fingerprint error handling
UtilService.genrateFingerPrint() currently prints the exception and returns the literal string "Error".

That is unsafe: two failed fingerprint calculations could look like matching fingerprints.

Make fingerprint generation either return a valid SHA-256 fingerprint or fail explicitly. Do not return a placeholder fingerprint.
F. Fix WebhookDelivery initialization
Ensure a new delivery starts with:
- status = PENDING
- an initialized, empty attempts list
Expose only the getters and state-changing methods you actually need. Avoid adding a large builder/API unless it helps.
3. What to implement next — in this exact order
This is the intentionally limited scope. Complete these items and stop.
Step 1 — Store deliveries
Add a simple in-memory DeliveryRepository (or a private map in a small repository class).

It needs only the operations required by this exercise:
- Save a delivery.
- Find a delivery by ID.
Change the fan-out code so every generated delivery is actually saved. Do not just create a local list and throw it away.
Step 2 — Add a transport abstraction
Create a small interface:
public interface WebhookTransport {
    DeliveryOutcome send(String endpointUrl, String payload);
}
Create a fake implementation that returns a configurable outcome. It must not make real HTTP calls.

For example, configure it to return SUCCESS, RETRYABLE_FAILURE, or PERMANENT_FAILURE during tests.
Step 3 — Process one delivery
Create a DeliveryProcessor responsible for one delivery at a time:
1. Find the delivery.
2. Obtain the event and subscription data it needs.
3. Call the fake transport.
4. Record a DeliveryAttempt.
5. Update the delivery status based on the outcome.
Keep this sequential. No thread pools, schedulers, queues, or parallel workers.
Step 4 — Add a small retry policy
Implement only:
- Success → DELIVERED.
- Permanent failure → FAILED_PERMANENTLY.
- Retryable failure → RETRY_SCHEDULED, if attempts remain.
- Maximum attempts reached → FAILED_PERMANENTLY.
For this challenge, a simple fixed retry delay is acceptable if exponential backoff would consume too much time. Keep the retry decision in a small policy class/method rather than scattering it through the processor.

You can expose a method to process a retry manually. No scheduler is required.
Step 5 — Finish the minimal API
Complete only the endpoints you need:
- POST /api/webhooks/subscriptions
- POST /api/webhooks/events
- GET /api/webhooks/deliveries/{id}
The event endpoint should return the event that was accepted/created. Do not make its response mean that every remote webhook has been delivered.

For this exercise, event creation can synchronously create the matching delivery records. Delivery attempts can be invoked separately through the service or a simple manual endpoint if you need one.
Step 6 — Add focused tests
At minimum, test:
1. A subscription only matches event types it subscribed to and only while active.
2. Publishing an event creates one delivery for each matching active subscription.
3. Repeating an event ID with identical content does not create a second event or duplicate deliveries.
4. Repeating an event ID with different content is rejected.
5. A successful transport outcome marks the delivery DELIVERED.
6. A retryable outcome schedules a retry.
7. A permanent failure becomes FAILED_PERMANENTLY.
4. Explicitly out of scope — do not implement now
These are not part of the finish line for this version:
- HMAC signing and signature verification.
- Public/private key cryptography.
- Transactional outbox.
- Crash recovery for partially completed fan-out.
- Database or distributed transactions.
- Kafka, RabbitMQ, or another message broker.
- @Async, thread pools, or concurrent delivery workers.
- Distributed locks or multi-instance coordination.
- Circuit breakers, rate limiting, delivery ordering, or dead-letter queues.
- Production-grade secret management.
Do not add these because they sound impressive. They will distract from finishing the actual exercise.
5. Definition of done
You are done when this basic flow works:
Create / enable subscriptions
          |
          v
       Publish event
          |
          v
  Validate + fingerprint
          |
          v
  Save or return existing event
          |
          v
 Find active matching subscriptions
          |
          v
 Save one delivery per subscription
          |
          v
   Process a delivery manually
          |
          v
  Fake transport returns outcome
          |
          v
 Record attempt + update status
          |
          v
 Retry manually when eligible
A delivery must be retrievable by ID so you can inspect its status and attempt history.
6. Final blunt assessment
You have done the setup work. You have not yet delivered the central behaviour: a saved delivery being processed, recording an outcome, and moving to the correct state.

Your next move is not another abstraction, another design pattern, or another architecture diagram.
1. Fix the bugs listed above.
2. Persist the delivery objects you already construct.
3. Make one delivery go through the fake transport.
4. Record its attempt and update its status.
5. Add the retry decision.
6. Test the flow.
If you finish those things cleanly, you have completed a legitimate small backend LLD challenge.

Do not chase the stretch goals. Finish the boring, working version