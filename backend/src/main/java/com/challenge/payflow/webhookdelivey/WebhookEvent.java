package com.challenge.payflow.webhookdelivey;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Id;


public class WebhookEvent {
    private UUID id;
    private String eventType;
    private String payload;
    private Instant createdAt;
    private String fingerPrint;
    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }
    public String getEventType() {
        return eventType;
    }
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    public String getPayload() {
        return payload;
    }
    public void setPayload(String payload) {
        this.payload = payload;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    public String getFingerPrint() {
        return this.fingerPrint;
    }
    public WebhookEvent(UUID id, String eventType, String payload, Instant createdAt, String fingerPrint) {
        this.id = id;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = createdAt;
        this.fingerPrint = fingerPrint;
    }



}