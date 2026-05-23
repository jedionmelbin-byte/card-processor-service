package com.xprotech.cardprocessor.application.port.input;

import com.xprotech.cardprocessor.domain.event.CardIssueCreatedEvent;
import com.xprotech.cardprocessor.domain.event.CloudEvent;
import reactor.core.publisher.Mono;

public interface CardProcessorUseCase {
    Mono<Void> process(CloudEvent<CardIssueCreatedEvent> event);

    Mono<Void> publishDlq(
            CloudEvent<CardIssueCreatedEvent> originalEvent,
            Throwable throwable,
            Integer attempts
    );
}
