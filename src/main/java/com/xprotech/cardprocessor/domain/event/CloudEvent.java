package com.xprotech.cardprocessor.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CloudEvent<T> {

    private Long id;
    private String source;
    private String type;
    private Instant time;
    private T data;
}