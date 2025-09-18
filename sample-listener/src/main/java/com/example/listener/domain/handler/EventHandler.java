package com.example.listener.domain.handler;

/**
 * Defines a generic contract for handling specific types of events consumed from a message stream
 * (e.g., Redis Streams). Each implementation of this interface is responsible for a single event type.
 *
 * @param <T> The class of the event payload this handler can process.
 */
public interface EventHandler<T> {

    /**
     * Specifies the event payload class that this handler is responsible for.
     * This is used by the generic listener to correctly deserialize and route an incoming
     * message to the appropriate handler.
     *
     * @return the {@code Class} of the event type this handler supports.
     */
    Class<T> getEventType();

    /**
     * Returns the key of the Redis Stream that this handler is associated with.
     * <p>
     * This is primarily used at application startup to build a cache that maps
     * a stream name to its corresponding event type, optimizing the lookup process
     * for incoming messages.
     *
     * @return the name of the associated Redis Stream.
     */
    String getSupportedStreamName();

    /**
     * The core logic for processing a specific event. This method is invoked by the
     * generic listener when an event of the supported type is received.
     *
     * @param event the specific event payload, typed to {@code T}, to be processed.
     */
    void handleEvent(T event);

}
