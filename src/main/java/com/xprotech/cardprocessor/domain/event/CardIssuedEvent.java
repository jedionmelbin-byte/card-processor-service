package com.xprotech.cardprocessor.domain.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardIssuedEvent {
    private String requestId;
    private String cardId;
    private String cardNumber;
    private String expirationDate;
    private String cvv;
    private String type;
    private String currency;
    private String status;
}