package com.example.listener.listener;

import com.example.listener.domain.DebeziumMessage;
import com.example.listener.domain.handler.EventHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class GenericStreamListener implements StreamListener<String, ObjectRecord<String, String>> {

    private final ObjectMapper objectMapper;
    private final Map<Class<?>, EventHandler<?>> handlers;
    private final Map<String, Class<?>> eventTypeCache = new ConcurrentHashMap<>();

    public GenericStreamListener(ObjectMapper objectMapper, List<EventHandler<?>> handlers) {
        this.objectMapper = objectMapper;
        this.handlers = handlers.stream()
                .collect(Collectors.toMap(EventHandler::getEventType, h -> h));

        // Pré-popula o cache na inicialização
        initializeEventTypeCache();
    }

    @Override
    public void onMessage(ObjectRecord<String, String> message) {
        try {
            String body = message.getValue();

            // 1. Converte pro wrapper do Debezium
            DebeziumMessage debeziumMessage = objectMapper.readValue(body, DebeziumMessage.class);

            // 2. Decide qual evento processar com base no stream (ou metadados)
            String stream = message.getStream();
            Class<?> eventType = resolveEventType(stream);

            if (eventType == null) {
                log.warn("Nenhum handler registrado para stream: {}", stream);
                return;
            }
            // 3. Converte o payload interno para o evento correto
            Object event = objectMapper.readValue(debeziumMessage.getPayload(), eventType);

            // 4. Envia para o handler correspondente
            EventHandler handler = handlers.get(eventType);

            if (handler != null) {
                handler.handleEvent(event);
            } else {
                log.warn("Handler não encontrado para tipo {}", eventType.getSimpleName());
            }

        } catch (Exception e) {
            //TODO: adicionar DLQ
            log.error("Erro ao processar mensagem do Redis Stream: {}", message, e);
        }
    }

    private void initializeEventTypeCache() {
        log.info("Initializing event type cache...");
        for (EventHandler<?> handler : handlers.values()) {
            String supportedStream = handler.getSupportedStreamName();
            eventTypeCache.put(supportedStream, handler.getEventType());
        }
        log.info("Event type cache initialized with {} entries.", eventTypeCache.size());
    }

    private Class<?> resolveEventType(String stream) {
        return eventTypeCache.get(stream);
    }
}