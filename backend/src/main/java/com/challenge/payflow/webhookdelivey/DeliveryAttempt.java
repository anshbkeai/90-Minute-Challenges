package com.challenge.payflow.webhookdelivey;

import java.time.Instant;

public record DeliveryAttempt(
    int attemptNumber,
    Instant attemptedAt,
    DeliveryOutcome outcome,
    String errorDescription
) {}
