package com.account.infraestructure.output.repository.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Table("movement")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class MovementEntity {
    @Id
    private UUID id;

    @Column("account_number")
    private String accountNumber;

    private LocalDate fecha;
    private String tipo;           // Deposito | Retiro
    private BigDecimal valor;
    private BigDecimal saldo;

    @Column("idempotency_key")
    private String idempotencyKey; // nullable
}
