package com.challenge.payflow.webhookdelivey;

public enum DeliveryOutcome {
    SUCCESS,
    RETRYABLE_FAILURE,
    PERMANENT_FAILURE,
    RATE_LIMITED
}