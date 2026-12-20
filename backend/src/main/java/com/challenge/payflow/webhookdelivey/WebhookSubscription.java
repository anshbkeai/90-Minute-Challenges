package com.challenge.payflow.webhookdelivey;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WebhookSubscription {
    private UUID id;
    private String customerId;
    private String endpointUrl;
    private Set<String> eventTypes;
    private boolean active;
    private String signingSecret;

    public WebhookSubscription(UUID id, String customerId, String endpointUrl, Set<String> eventTypes, boolean active,
            String signingSecret) {
        this.id = id;
        this.customerId = customerId;
        this.endpointUrl = endpointUrl;
        this.eventTypes = eventTypes;
        this.active = active;
        this.signingSecret = signingSecret;
    }

    public void addEvent(String eventType) {
        if(this.eventTypes.isEmpty()) {
            this.eventTypes = new HashSet<>();
            this.eventTypes.add(eventType);
        }
        else {
            this.eventTypes.add(eventType);
        }
    }

    public boolean isEventExist(String eventType) {
        if(this.eventTypes.isEmpty()) return  false;
        return this.eventTypes.contains(eventType);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getSigningSecret() {
        return signingSecret;
    }
    public UUID getId() {
        return id;
    }

   
    



    
}
