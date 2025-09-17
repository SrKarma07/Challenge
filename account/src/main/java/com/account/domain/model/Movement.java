package com.account.domain.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Movement {
    private String id;               // UUID en String
    private String accountNumber;    // numeroCuenta
    private LocalDate fecha;
    private String tipo;             // Deposito | Retiro
    private BigDecimal valor;
    private BigDecimal saldo;        // saldo resultante (antes era saldoDisponible)
    private String detalle;

    // Nuevo para idempotencia (opcional)
    private String idempotencyKey;
}
