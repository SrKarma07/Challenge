package com.account.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MovementDetail {
    private LocalDate fecha;
    private String tipo;          // Deposito | Retiro
    private BigDecimal valor;     // monto positivo en contrato; en dominio usamos signo aplicado en MovementService
    private BigDecimal saldo;     // saldo de cuenta tras aplicar el movimiento
}
