package com.account.domain.model;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AccountSummary {
    private String cuentaNumero;               // número de cuenta
    private String tipo;                       // Ahorro | Corriente
    private Boolean estado;                    // activa/inactiva
    private BigDecimal saldo;                  // saldo actual
    private List<MovementDetail> movimientos;  // detalle en el rango solicitado
}
