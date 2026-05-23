package com.xprotech.cardprocessor.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Customer {
    private String documentType;

    private String documentNumber;

    private String fullName;

    private String age;

    private String email;
}
