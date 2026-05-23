package com.xprotech.cardprocessor.domain.event;

import com.xprotech.cardprocessor.domain.model.Customer;
import com.xprotech.cardprocessor.domain.model.Product;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardIssueCreatedEvent {
    private String id;
    private Customer customer;
    private Product product;
    private String status;
    private Boolean forceError;
}
