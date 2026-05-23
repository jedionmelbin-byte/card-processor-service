package com.xprotech.cardprocessor.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.kafka.topics")
public class KafkaTopicProperties {

    private String cardRequested;

    private String cardIssued;

    private String cardRequestedDlq;
}
