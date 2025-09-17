package com.account.domain.model;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder(toBuilder = true)
public class Account {

    /**
     * PK: número de cuenta (cadena libre según enunciado).
     */
    private String numero;

    /**
     * Tipo de cuenta (p.ej. "Ahorros", "Corriente").
     * Lo manejamos como String para simplificar el mapeo y el OpenAPI.
     */
    private String tipo;

    /**
     * Saldo actual (se actualiza vía movimientos).
     */
    @Builder.Default
    private BigDecimal saldo = BigDecimal.ZERO;

    /**
     * Estado (activa/inactiva).
     */
    private Boolean estado;

    /**
     * Relación con el cliente dueño de la cuenta.
     * (Se usará para reportes y validaciones)
     */
    private String customerId;
}
