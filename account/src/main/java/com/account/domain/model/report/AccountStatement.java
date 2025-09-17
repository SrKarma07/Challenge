package com.account.domain.model.report;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Agregado para el reporte de estado de cuenta (F4).
 */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder(toBuilder = true)
public class AccountStatement {

    private String customerId;
    private LocalDate from;
    private LocalDate to;

    private List<AccountSummary> cuentas;

    // ====== Tipos internos del reporte ======
    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder(toBuilder = true)
    public static class AccountSummary {
        private String numeroCuenta;
        private String tipo;
        private BigDecimal saldoActual;
        private List<MovementDetail> movimientos;
    }

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder(toBuilder = true)
    public static class MovementDetail {
        private LocalDate fecha;
        private String tipo;
        private BigDecimal valor;
        private BigDecimal saldo;
    }
}
