package com.account.application.service;

import com.account.application.input.port.MovementServicePort;
import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.exception.BusinessRuleException;
import com.account.domain.exception.NotFoundException;
import com.account.domain.model.Account;
import com.account.domain.model.Movement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovementService implements MovementServicePort {

    private final AccountRepositoryPort accountRepo;
    private final MovementRepositoryPort movementRepo;

    @Override
    public Flux<Movement> list() {
        return movementRepo.findAll();
    }

    @Override
    public Mono<Movement> getById(String movementId) {
        return movementRepo.findById(movementId)
                .switchIfEmpty(Mono.error(new NotFoundException("Movimiento", "id=" + movementId)));
    }

    @Override
    public Mono<Movement> create(Movement m, String idempotencyKey) {
        Mono<Movement> already = Mono.empty();

        // ✅ si usas idempotencia, llama al método; si no, puedes eliminar este bloque
        if (StringUtils.isNotBlank(idempotencyKey)) {
            already = movementRepo.findFirstByIdempotencyKey(idempotencyKey);
        }

        return already.switchIfEmpty(
                accountRepo.findByNumber(m.getAccountNumber())
                        .switchIfEmpty(Mono.error(new NotFoundException("Cuenta", "numero=" + m.getAccountNumber())))
                        .flatMap(acc -> aplicarMovimientoYGuardar(acc, m, idempotencyKey))
        );
    }

    @Override
    public Mono<Movement> update(String movementId, Movement patch) {
        return getById(movementId).flatMap(actual -> {
            var merged = actual.toBuilder()
                    .detalle(patch.getDetalle() != null ? patch.getDetalle() : actual.getDetalle())
                    .build();
            return movementRepo.save(merged);
        }).doOnSuccess(u -> log.info("[movement] actualizado id={}", u.getId()));
    }

    @Override
    public Mono<Void> delete(String movementId) {
        return getById(movementId)
                .flatMap(m -> movementRepo.deleteById(m.getId()))
                .doOnSuccess(v -> log.info("[movement] eliminado id={}", movementId));
    }

    @Override
    public Flux<Movement> listByAccountBetween(String accountNumber, LocalDate from, LocalDate to) {
        return movementRepo.findByAccountAndDateRange(accountNumber, from, to);
    }

    private Mono<Movement> aplicarMovimientoYGuardar(Account acc, Movement m, String idempotencyKey) {
        BigDecimal nuevoSaldo = acc.getSaldo().add(m.getValor()); // valor puede ser negativo

        if (nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            return Mono.error(new BusinessRuleException("Saldo no disponible"));
        }

        var toSave = m.toBuilder()
                .saldo(nuevoSaldo) // en dominio Movement el campo es 'saldo'
                .idempotencyKey(StringUtils.isBlank(idempotencyKey) ? null : idempotencyKey)
                .build();

        // ✅ el port expone updateSaldo(String, BigDecimal)
        return movementRepo.save(toSave)
                .flatMap(saved -> accountRepo.updateSaldo(acc.getNumero(), nuevoSaldo).thenReturn(saved))
                .doOnSuccess(saved -> log.info("[movement] registrado cuenta={} nuevoSaldo={}",
                        acc.getNumero(), nuevoSaldo));
    }
}
