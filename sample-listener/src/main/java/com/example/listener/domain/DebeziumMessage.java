package com.example.listener.domain;

import lombok.Data;

@Data
public class DebeziumMessage {
    private Object schema;
    private String payload;
}