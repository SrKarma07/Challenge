package com.customer.infraestructure.output.repository.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("person")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class PersonEntity {
    @Id
    private Long personId;
    private String name;
    private String gender;
    private Integer age;
    private String identification;
    private String address;
    private String phoneNumber;
}
