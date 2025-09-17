package com.account.infraestructure.input.adapter.rest.controller;

import com.account.application.input.port.ReportServicePort;
import com.account.domain.model.AccountStatement;
import com.account.infraestructure.input.adapter.rest.api.ReportesApi;
import com.account.infraestructure.input.adapter.rest.dto.EstadoCuentaResponse;
import com.account.infraestructure.input.adapter.rest.mapper.ReportControllerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDate; // <-- si tu interfaz generada usa String, elimina esta import y cambia los tipos.

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController implements ReportesApi {

    private final ReportServicePort service;
    private final ReportControllerMapper mapper;

    @Override
    public Mono<ResponseEntity<EstadoCuentaResponse>> getEstadoCuenta(
            String customerId,  // cámbialo a LocalDate si la interfaz generada te lo pide
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            ServerWebExchange exchange
    ) {
        log.info("|-> [report] getEstadoCuenta start customerId={} desde={} hasta={}", customerId, fechaDesde, fechaHasta);
        Mono<AccountStatement> reportMono = service.getAccountStatement(customerId, fechaDesde, fechaHasta);
        return reportMono
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .doOnSuccess(r -> log.info("<-| [report] getEstadoCuenta finished successfully"))
                .doOnError(e -> log.error("<-| [report] getEstadoCuenta finished with error: {}", e.getMessage()));
    }
}
