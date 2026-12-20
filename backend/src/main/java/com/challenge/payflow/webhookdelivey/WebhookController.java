package com.challenge.payflow.webhookdelivey;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    @Autowired
    public  WebhookSubService webhookSubService;


    @PostMapping("/subscriptions")
    public ResponseEntity<?> registerSubscription(@RequestBody CreateWebhookSub createWebhookSub) {
        WebhookSubscription subscription = webhookSubService.create(createWebhookSub.cust() , createWebhookSub.endpoint() , createWebhookSub.eventType());
        return ResponseEntity.ok(subscription);
    }

    @PostMapping("/events")
    public ResponseEntity<?> publishEvent() {
        return null;
    }

    @GetMapping("/deliveries/{id}")
    public ResponseEntity<?> getDelivery(@PathVariable UUID id) {
        return null;
    }
}
