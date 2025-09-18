package com.example.listener.config;

import com.example.listener.listener.GenericStreamListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.ObjectRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.stream.StreamMessageListenerContainer;

import java.time.Duration;
import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RedisStreamConfig {

    private final RedisConnectionFactory connectionFactory;
    private final GenericStreamListener genericStreamListener;
    private final RedisStreamProperties redisStreamProperties;

    @Bean(destroyMethod = "stop")
    public StreamMessageListenerContainer<String, ObjectRecord<String, String>> streamContainer() {
        String consumerGroup = redisStreamProperties.getConsumerGroup();
        String consumerName = redisStreamProperties.getConsumerName();
        Consumer consumer = Consumer.from(consumerGroup, consumerName);

        var options = StreamMessageListenerContainer
                .StreamMessageListenerContainerOptions
                .builder()
                .pollTimeout(Duration.ofSeconds(1))
                .targetType(String.class)
                .build();

        var container = StreamMessageListenerContainer.create(connectionFactory, options);

        List<String> streams = redisStreamProperties.getStreams();
        for (String stream : streams) {
            try {
                connectionFactory.getConnection().xGroupCreate(
                        stream.getBytes(),
                        consumerGroup,
                        ReadOffset.latest(), //vai começar a consumir somente mensagens novas se quiser backlog, troque para ReadOffset.from("0")
                        true // mkstream
                );
                log.info("Consumer group '{}' criado/validado para stream '{}'", consumerGroup, stream);
            } catch (Exception e) {
                log.warn("Consumer group '{}' pode já existir para stream '{}'. Detalhes: {}", consumerGroup, stream, e.getMessage());
            }

            container.receive(consumer, StreamOffset.create(stream, ReadOffset.lastConsumed()), genericStreamListener);
        }

        container.start();
        return container;
    }
}