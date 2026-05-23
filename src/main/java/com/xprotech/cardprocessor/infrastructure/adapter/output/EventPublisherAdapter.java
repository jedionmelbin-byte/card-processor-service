package com.xprotech.cardprocessor.infrastructure.adapter.output;

import com.xprotech.cardprocessor.application.port.output.EventPublisherPort;
import com.xprotech.cardprocessor.domain.event.CloudEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class EventPublisherAdapter implements EventPublisherPort<CloudEvent<?>> {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public Mono<Void> publish(String key, CloudEvent<?> event) {

        return Mono.create(sink ->
                kafkaTemplate.send(event.getType(), key, event)
                        .whenComplete((result, ex) -> {
                            if (ex != null) {
                                sink.error(ex);
                                return;
                            }

                            sink.success();
                        })
        );
    }
}