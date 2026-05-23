package com.xprotech.cardprocessor.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xprotech.cardprocessor.application.port.input.CardProcessorUseCase;
import com.xprotech.cardprocessor.application.port.output.EventPublisherPort;
import com.xprotech.cardprocessor.domain.event.CardIssueCreatedEvent;
import com.xprotech.cardprocessor.domain.event.CardIssueDlqEvent;
import com.xprotech.cardprocessor.domain.event.CardIssuedEvent;
import com.xprotech.cardprocessor.domain.event.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.YearMonth;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardProcessorService implements CardProcessorUseCase {

    private static final String STATUS_ISSUED = "ISSUED";
    private static final String EVENT_CARD_ISSUED = "io.cards.issued.v1";
    private static final String EVENT_CARD_REQUESTED_DLQ = "io.card.requested.v1.dlq";

    private final EventPublisherPort<CloudEvent<?>> eventPublisherPort;

    private final ObjectMapper objectMapper;

    private final AtomicLong eventSequence = new AtomicLong(1);

    private final SecureRandom random = new SecureRandom();

    @Override
    public Mono<Void> process(CloudEvent<CardIssueCreatedEvent> event) {
        return simulateExternalCall()
                .then(Mono.defer(() -> processInternal(event)));
    }

    @Override
    public Mono<Void> publishDlq(CloudEvent<CardIssueCreatedEvent> originalEvent,
                                 Throwable throwable, Integer attempts) {
        CardIssueDlqEvent dlqData = CardIssueDlqEvent.builder()
                .requestId(originalEvent.getSource())
                .reason(throwable.getMessage())
                .attempts(attempts)
                .originalPayload(originalEvent.getData())
                .build();

        CloudEvent<CardIssueDlqEvent> dlqEvent = CloudEvent.<CardIssueDlqEvent>builder()
                .id(eventSequence.getAndIncrement())
                .source(originalEvent.getSource())
                .type(EVENT_CARD_REQUESTED_DLQ)
                .time(Instant.now())
                .data(dlqData)
                .build();

        return eventPublisherPort.publish(originalEvent.getSource(), dlqEvent)
                .doOnSuccess(unused ->
                        log.warn("Event sent to DLQ. requestId={}, attempts={}",
                                originalEvent.getSource(), attempts)
                );
    }

    private Mono<Void> processInternal(CloudEvent<CardIssueCreatedEvent> event) {

        CardIssueCreatedEvent data = objectMapper.convertValue(
                event.getData(),
                CardIssueCreatedEvent.class
        );

        if (Boolean.TRUE.equals(data.getForceError())) {
            return Mono.error(new RuntimeException("Forced error for testing DLQ"));
        }

        boolean success = random.nextInt(100) >= 30;

        if (!success) {
            return Mono.error(new RuntimeException("Random card processor error"));
        }

        CardIssuedEvent issuedData = CardIssuedEvent.builder()
                .requestId(data.getId())
                .cardId(UUID.randomUUID().toString())
                .cardNumber(generateCardNumber())
                .expirationDate(generateExpirationDate())
                .cvv(generateCvv())
                .type(data.getProduct().getType())
                .currency(data.getProduct().getCurrency())
                .status(STATUS_ISSUED)
                .build();

        CloudEvent<CardIssuedEvent> issuedEvent = CloudEvent.<CardIssuedEvent>builder()
                .id(eventSequence.getAndIncrement())
                .source(event.getSource())
                .type(EVENT_CARD_ISSUED)
                .time(Instant.now())
                .data(issuedData)
                .build();

        return eventPublisherPort.publish(event.getSource(), issuedEvent);
    }

    private Mono<Void> simulateExternalCall() {
        int delay = 200 + random.nextInt(301);
        return Mono.delay(Duration.ofMillis(delay)).then();
    }

    private String generateCardNumber() {
        return "4" + String.format("%015d", Math.abs(random.nextLong()) % 1_000_000_000_000_000L);
    }

    private String generateExpirationDate() {
        return YearMonth.now().plusYears(4).toString();
    }

    private String generateCvv() {
        return String.format("%03d", random.nextInt(1000));
    }
}