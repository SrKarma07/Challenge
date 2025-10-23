package com.account.application.service;

import com.account.application.input.port.MovementServicePort;
import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.exception.AccountClosedException;
import com.account.domain.exception.InsufficientBalanceException;
import com.account.domain.exception.NotFoundException;
import com.account.domain.exception.InvalidRequestException;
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
                .switchIfEmpty(Mono.error(NotFoundException.movementById(movementId)));
    }

    @Override
    public Mono<Movement> create(Movement m, String idempotencyKey) {
        if (m == null) {
            return Mono.error(InvalidRequestException.generic("Movement body cannot be null"));
        }
        if (m.getAccountNumber() == null || m.getAccountNumber().isBlank()) {
            return Mono.error(new InvalidRequestException("accountNumber is required", null));
        }
        if (m.getValue() == null) {
            return Mono.error(new InvalidRequestException("value is required", null));
        }

        Mono<Movement> already = Mono.empty();
        if (StringUtils.isNotBlank(idempotencyKey)) {
            already = movementRepo.findFirstByIdempotencyKey(idempotencyKey);
        }

        return already.switchIfEmpty(
                accountRepo.findByNumber(m.getAccountNumber())
                        .switchIfEmpty(Mono.error(NotFoundException.accountByNumber(m.getAccountNumber())))
                        .flatMap(acc -> applyMovementAndSave(acc, m, idempotencyKey))
        );
    }

    @Override
    public Mono<Movement> update(String movementId, Movement patch) {
        return getById(movementId).flatMap(actual -> {
            var merged = actual.toBuilder()
                    .detail(patch.getDetail() != null ? patch.getDetail() : actual.getDetail())
                    .build();
            return movementRepo.save(merged);
        }).doOnSuccess(u -> log.info("[movement] update id={}", u.getId()));
    }

    @Override
    public Mono<Void> delete(String movementId) {
        return getById(movementId)
                .flatMap(m -> movementRepo.deleteById(m.getId()))
                .doOnSuccess(v -> log.info("[movement] deleted id={}", movementId));
    }

    @Override
    public Flux<Movement> listByAccountBetween(String accountNumber, LocalDate from, LocalDate to) {
        return movementRepo.findByAccountAndDateRange(accountNumber, from, to);
    }

    private Mono<Movement> applyMovementAndSave(Account acc, Movement m, String idempotencyKey) {
        if (Boolean.FALSE.equals(acc.getState())) {
            return Mono.error(new AccountClosedException(acc.getNumber()));
        }

        BigDecimal requestedChange = (m.getValue() == null) ? BigDecimal.ZERO : m.getValue();
        BigDecimal newBalance = acc.getBalance().add(requestedChange);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            return Mono.error(new InsufficientBalanceException(acc.getNumber(), acc.getBalance(), requestedChange));
        }

        var toSave = m.toBuilder()
                .balance(newBalance)
                .idempotencyKey(StringUtils.isBlank(idempotencyKey) ? null : idempotencyKey)
                .build();

        return movementRepo.save(toSave)
                .flatMap(saved -> accountRepo.updateBalance(acc.getNumber(), newBalance).thenReturn(saved))
                .doOnSuccess(saved -> log.info("[movement] registered account={} newBalance={}",
                        acc.getNumber(), newBalance));
    }
}
