package com.account.application.service;

import com.account.application.input.port.ReportServicePort;
import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.model.AccountStatement;
import com.account.domain.model.AccountSummary;
import com.account.domain.model.MovementDetail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService implements ReportServicePort {

    private final AccountRepositoryPort accountRepo;
    private final MovementRepositoryPort movementRepo;

    @Override
    public Mono<AccountStatement> getAccountStatement(String customerId, LocalDate from, LocalDate to) {
        Flux<AccountSummary> summariesFlux = accountRepo.findByCustomerId(customerId)
                .flatMap(acc ->
                        movementRepo.findByAccountAndDateRange(acc.getNumero(), from, to)
                                .map(m -> MovementDetail.builder()
                                        .fecha(m.getFecha())
                                        .tipo(m.getTipo())
                                        .valor(m.getValor())
                                        .saldo(m.getSaldo())
                                        .build())
                                .collectList()
                                .map(movs -> AccountSummary.builder()
                                        .cuentaNumero(acc.getNumero())
                                        .tipo(acc.getTipo())
                                        .estado(acc.getEstado())
                                        .saldo(acc.getSaldo())
                                        .movimientos(movs)
                                        .build())
                );

        return summariesFlux.collectList()
                .map(summaries -> AccountStatement.builder()
                        .customerId(customerId)
                        .fechaDesde(from)
                        .fechaHasta(to)
                        .cuentas(summaries)
                        .build())
                .doOnSuccess(r -> log.info("[report] statement cliente={} cuentas={} rango=[{},{}]",
                        customerId,
                        (r.getCuentas() != null ? r.getCuentas().size() : 0),
                        from, to));
    }
}
