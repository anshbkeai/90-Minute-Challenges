package com.challenge.payflow.webhookdelivey;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WebhookDelivery {
    private UUID id;
    private UUID eventId;
    private UUID subscriptionId;
    private DeliveryStatus status;
    private Instant nextAttemptAt;
    private List<DeliveryAttempt> attempts;

    public void appendAttempt(DeliveryAttempt attempt) {
        if (attempts == null) {
            attempts = new ArrayList<>();
        }
        attempts.add(attempt);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID eventId;
        private UUID subscriptionId;
        private DeliveryStatus status;
        private Instant nextAttemptAt;
        private List<DeliveryAttempt> attempts;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder eventId(UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder subscriptionId(UUID subscriptionId) {
            this.subscriptionId = subscriptionId;
            return this;
        }

        public Builder status(DeliveryStatus status) {
            this.status = status;
            return this;
        }

        public Builder nextAttemptAt(Instant nextAttemptAt) {
            this.nextAttemptAt = nextAttemptAt;
            return this;
        }

        public Builder attempts(List<DeliveryAttempt> attempts) {
            this.attempts = attempts;
            return this;
        }

        public WebhookDelivery build() {
            WebhookDelivery delivery = new WebhookDelivery();
            delivery.id = id;
            delivery.eventId = eventId;
            delivery.subscriptionId = subscriptionId;
            delivery.status = status;
            delivery.nextAttemptAt = nextAttemptAt;
            delivery.attempts = attempts;
            return delivery;
        }
    }
}
