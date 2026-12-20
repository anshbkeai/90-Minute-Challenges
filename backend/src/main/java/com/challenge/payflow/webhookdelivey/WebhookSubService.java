package com.challenge.payflow.webhookdelivey;



import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import javax.management.RuntimeErrorException;

import org.springframework.stereotype.Service;

@Service
public class WebhookSubService {

    // what does it does is about tat

    // create a sub
    
    private final WebhookController webhookController;
    // in mmeory db 
    public ConcurrentHashMap<String,WebhookSubscription> subRepo = new ConcurrentHashMap<>();

    WebhookSubService(WebhookController webhookController) {
        this.webhookController = webhookController;
    }

    public WebhookSubscription create(String custId , String endpoint , Set<String> eventTypes) {
        UUID subId = UUID.randomUUID();
        WebhookSubscription subscription = new WebhookSubscription(subId, custId, endpoint, eventTypes, true, "test");
        subRepo.put(subId.toString(), subscription);
        return subscription;

    }

    public WebhookSubscription disable(String id ) {
        if(subRepo.contains(id)) {
            subRepo.get(id).setActive(false); // if already disbale so no problem 
            return subRepo.get(id);
        }
        throw new RuntimeErrorException(new Error("No event for that " + id));
    }

    public WebhookSubscription enable(String id ) {
        if(subRepo.contains(id)) {
            subRepo.get(id).setActive(true);
            return subRepo.get(id);
        }
        throw new RuntimeErrorException(new Error("No event for that " + id));
    }

    public void publishEvent(WebhookEvent event) {
        // TODO Auto-generated method stub
        // create the delivey for his 

       List<WebhookDelivery> webhookDeliveryList = subRepo.values().stream()
                                        .filter(x -> (x.isActive() && x.isEventExist(event.getEventType())))
                                        .map(x -> createWebhookDelivery(x.getId() , event.getId())).toList();
        
    }

    private WebhookDelivery createWebhookDelivery(UUID subId , UUID eventId) {
        WebhookDelivery webhookDelivery = WebhookDelivery.builder().eventId(eventId)
                                                        .subscriptionId(subId)
                                                        .id(UUID.randomUUID())
                                                        .status(DeliveryStatus.PENDING).build();
        return  webhookDelivery;
        
    }

}
