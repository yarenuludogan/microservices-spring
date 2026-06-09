package com.turkcell.order_service.service;

import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import com.turkcell.order_service.event.OrderCreatedEvent;

@Service
public class OrderEventPublisher {

    private static final String ORDER_CREATED_BINDING = "orderCreatedEvent-out-0";

    private final StreamBridge streamBridge;

    public OrderEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void publish(OrderCreatedEvent event) {
        boolean sent = streamBridge.send(ORDER_CREATED_BINDING, event);
        if (!sent) {
            throw new IllegalStateException("OrderCreatedEvent could not be published for order: " + event.orderId());
        }
    }
}
