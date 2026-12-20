package com.challenge.payflow.webhookdelivey;

import java.util.Set;

public record CreateWebhookSub(String cust , String endpoint , Set<String> eventType) {

}
