package com.customer.domain.model;

import lombok.Builder;
import lombok.Value;

@Value @Builder
public class Person {
    String nombre;
    String genero;
    Integer edad;
    String identificacion;
    String direccion;
    String telefono;
}
