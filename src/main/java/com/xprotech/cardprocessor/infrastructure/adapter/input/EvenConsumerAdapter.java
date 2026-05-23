package com.xprotech.cardprocessor.infrastructure.adapter.input;

import com.xprotech.cardprocessor.application.port.input.CardProcessorUseCase;
import com.xprotech.cardprocessor.domain.event.CardIssueCreatedEvent;
import com.xprotech.cardprocessor.domain.event.CloudEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import reactor.util.retry.Retry;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class EvenConsumerAdapter {

    private final CardProcessorUseCase cardProcessorUseCase;

    @KafkaListener(
            topics = "${app.kafka.topics.card-requested}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consume(CloudEvent<CardIssueCreatedEvent> event) {

        cardProcessorUseCase.process(event)
                .retryWhen(
                        Retry.backoff(3, Duration.ofSeconds(1))
                                .maxBackoff(Duration.ofSeconds(4))
                                .doBeforeRetry(signal ->
                                        log.warn(
                                                "Retry processing card. requestId={}, attempt={}",
                                                event.getSource(),
                                                signal.totalRetries() + 1
                                        )
                                )
                )
                .doOnSuccess(unused ->
                        log.info("Card processed successfully. requestId={}", event.getSource())
                )
                .doOnError(ex ->
                        log.error("Error processing card. requestId={}", event.getSource(), ex)
                )
                .subscribe();
    }
}