package com.example.listener.domain.handler;

import com.example.listener.domain.events.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderCreatedEventHandler implements EventHandler<OrderCreatedEvent> {
    private static final String SUPPORTED_EVENT_TYPE = "outbox.event.OrderCreatedEvent";

    @Override
    public Class<OrderCreatedEvent> getEventType() {
        return OrderCreatedEvent.class;
    }

    @Override
    public void handleEvent(OrderCreatedEvent event) {
        // lógica de notificação aqui
        log.info("Processando OrderCreatedEvent: {}", event);
    }

    @Override
    public String getSupportedStreamName() {
        return SUPPORTED_EVENT_TYPE;
    }
}