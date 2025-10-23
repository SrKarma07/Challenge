package com.customer.infraestructure.output.repository.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.relational.core.mapping.Column;
import java.util.UUID;

@Table("customer")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerEntity {
    @Id
    private UUID id;

    @Column("person_id")
    private Long personId;
    private String password;
    private Boolean state;
}
