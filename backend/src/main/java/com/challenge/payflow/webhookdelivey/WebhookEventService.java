package com.challenge.payflow.webhookdelivey;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.management.RuntimeErrorException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WebhookEventService {
 
    public ConcurrentHashMap<String , WebhookEvent> webhookEventMap = new ConcurrentHashMap<>();

    @Autowired
    private WebhookSubService webhookSubService;

    public WebhookEvent createEvent(WebhookEventRecord webhookEventRecord) {
        // SINCE we need idoemety here so 
        String fingerPrintCalculated = UtilService.genrateFingerPrint(webhookEventRecord);
        synchronized(this) {
                if(webhookEventMap.containsKey(webhookEventRecord.id())) {
                String fingerPrintStored = webhookEventMap.get(webhookEventRecord.id()).getFingerPrint();
                if(fingerPrintStored.equals(fingerPrintCalculated))  {
                    return webhookEventMap.get(webhookEventRecord.id());
                }
                else {
                    throw new RuntimeErrorException(new Error("Reusing an event ID with different event content must return a conflict instead of replacing the original event."));
                }
                
            }
        }
        WebhookEvent event = new WebhookEvent(webhookEventRecord.id(), webhookEventRecord.eventType(), webhookEventRecord.payload(), Instant.now(), fingerPrintCalculated);

        webhookEventMap.put(event.getId().toString(), event);

        // process then measn find and sub 
        webhookSubService.publishEvent(event);

        return event;

    }
}
