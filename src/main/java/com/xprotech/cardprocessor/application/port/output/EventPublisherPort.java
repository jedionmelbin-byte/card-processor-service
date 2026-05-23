package com.xprotech.cardprocessor.application.port.output;

import reactor.core.publisher.Mono;

public interface EventPublisherPort<T> {
    Mono<Void> publish(String key, T event);
}