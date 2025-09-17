package com.account.infraestructure.input.adapter.rest.mapper;

import com.account.domain.model.AccountStatement;
import com.account.domain.model.AccountSummary;
import com.account.domain.model.MovementDetail;
import com.account.infraestructure.input.adapter.rest.dto.AccountResponse;
import com.account.infraestructure.input.adapter.rest.dto.EstadoCuentaResponse;
import com.account.infraestructure.input.adapter.rest.dto.EstadoCuentaResponseCuentasInner;
import com.account.infraestructure.input.adapter.rest.dto.MovementResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ReportControllerMapper {

    public EstadoCuentaResponse toResponse(AccountStatement report) {
        EstadoCuentaResponse dto = new EstadoCuentaResponse();
        dto.setCustomerId(report.getCustomerId());
        dto.setFechaDesde(report.getFechaDesde());
        dto.setFechaHasta(report.getFechaHasta());

        List<EstadoCuentaResponseCuentasInner> cuentas = new ArrayList<>();
        if (report.getCuentas() != null) {
            for (AccountSummary item : report.getCuentas()) {
                EstadoCuentaResponseCuentasInner inner = new EstadoCuentaResponseCuentasInner();

                // Cuenta
                AccountResponse acc = new AccountResponse();
                acc.setNumeroCuenta(item.getCuentaNumero());
                acc.setTipo(item.getTipo());
                acc.setEstado(Boolean.TRUE.equals(item.getEstado()));
                acc.setSaldo(item.getSaldo() != null ? item.getSaldo().doubleValue() : null);
                acc.setCustomerId(report.getCustomerId());
                inner.setCuenta(acc);

                // Movimientos
                List<MovementResponse> movResponses = new ArrayList<>();
                if (item.getMovimientos() != null) {
                    for (MovementDetail md : item.getMovimientos()) {
                        MovementResponse mr = new MovementResponse();
                        // id no es necesario en el reporte
                        mr.setNumeroCuenta(item.getCuentaNumero());
                        mr.setFecha(md.getFecha());
                        mr.setTipo(md.getTipo());
                        mr.setValor(md.getValor() != null ? md.getValor().doubleValue() : null);
                        mr.setSaldo(md.getSaldo() != null ? md.getSaldo().doubleValue() : null);
                        movResponses.add(mr);
                    }
                }
                inner.setMovimientos(movResponses);

                cuentas.add(inner);
            }
        }

        dto.setCuentas(cuentas);
        return dto;
    }
}
