package com.customer.domain.model;

import lombok.Builder;
import lombok.Value;

@Value @Builder
public class Customer {
    String id;           // PK única de cliente
    com.customer.domain.model.Person person;
    String contrasena;
    Boolean estado;
}
