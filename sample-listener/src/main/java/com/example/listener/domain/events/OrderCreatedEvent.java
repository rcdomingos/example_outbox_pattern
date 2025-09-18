package com.example.listener.domain.events;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OrderCreatedEvent {
    @JsonProperty("orderId")
    private String orderId;
    @JsonProperty("aprovador")
    private String aprovador;
    private String status;

}
