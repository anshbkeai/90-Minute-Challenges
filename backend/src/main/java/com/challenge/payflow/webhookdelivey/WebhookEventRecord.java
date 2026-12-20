package com.challenge.payflow.webhookdelivey;

import java.util.UUID;

public record WebhookEventRecord(UUID id , String eventType , String payload) {

}
