package com.customer.domain.model;

import lombok.Builder;
import lombok.Value;

@Value @Builder
public class Customer {
    String id;
    com.customer.domain.model.Person person;
    String password;
    Boolean state;
}
