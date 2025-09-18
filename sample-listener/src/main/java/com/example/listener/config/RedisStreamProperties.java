package com.example.listener.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Data
@Configuration
@ConfigurationProperties(prefix = "redis")
public class RedisStreamProperties {
    private List<String> streams;
    private String consumerGroup;
    private String consumerName;
}
