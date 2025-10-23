package com.account.infraestructure.input.adapter.rest.controller;

import com.account.application.input.port.ReportServicePort;
import com.account.domain.model.AccountStatement;
import com.account.infraestructure.input.adapter.rest.api.ReportesApi;
import com.account.infraestructure.input.adapter.rest.dto.AccountStatementResponse;
import com.account.infraestructure.input.adapter.rest.mapper.ReportControllerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController implements ReportesApi {

    private final ReportServicePort service;
    private final ReportControllerMapper mapper;

    @Override
    public Mono<ResponseEntity<AccountStatementResponse>> getAccountStatement(
            String customerId,
            LocalDate dateFrom,
            LocalDate dateTo,
            ServerWebExchange exchange
    ) {
        log.info("|-> [report] getAccountStatement start customerId={} from={} to={}", customerId, dateFrom, dateTo);
        Mono<AccountStatement> reportMono = service.getAccountStatement(customerId, dateFrom, dateTo);
        return reportMono
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .doOnSuccess(r -> log.info("<-| [report] getAccountStatement finished successfully"))
                .doOnError(e -> log.error("<-| [report] getAccountStatement finished with error: {}", e.getMessage()));
    }
}
