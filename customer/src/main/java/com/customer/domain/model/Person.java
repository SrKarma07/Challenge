package com.customer.domain.model;

import lombok.Builder;
import lombok.Value;

@Value @Builder
public class Person {
    String name;
    String gender;
    Integer age;
    String identification;
    String address;
    String phoneNumber;
}
