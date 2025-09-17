package com.account.application.service;

import com.account.application.input.port.AccountServicePort;
import com.account.application.output.port.AccountRepositoryPort;
import com.account.domain.exception.BusinessRuleException;
import com.account.domain.exception.NotFoundException;
import com.account.domain.model.Account;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;

import static org.apache.commons.lang3.ObjectUtils.firstNonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService implements AccountServicePort {

    private final AccountRepositoryPort repo;

    @Override
    public Flux<Account> list(String customerId) {
        if (customerId != null && !customerId.isBlank()) {
            return repo.findByCustomerId(customerId);
        }
        return repo.findAll();
    }

    @Override
    public Mono<Account> getByNumber(String accountNumber) {
        return repo.findByNumber(accountNumber)
                .switchIfEmpty(Mono.error(new NotFoundException("Cuenta", "numero=" + accountNumber)));
    }

    @Override
    public Mono<Account> create(Account a) {
        Objects.requireNonNull(a, "account no puede ser null");
        // La PK es el número de cuenta
        return repo.existsByNumber(a.getNumero())
                .flatMap(exists -> exists
                        ? Mono.error(new BusinessRuleException("El número de cuenta ya existe"))
                        : repo.save(a))
                .doOnSuccess(saved -> log.info("[account] creada numero={}", saved.getNumero()));
    }

    @Override
    public Mono<Account> update(String accountNumber, Account patch) {
        return getByNumber(accountNumber).flatMap(actual -> {
            var p = patch != null ? patch : Account.builder().build();

            var merged = Account.builder()
                    .numero(actual.getNumero()) // no cambia
                    .tipo(firstNonNull(p.getTipo(), actual.getTipo()))
                    .saldo(firstNonNull(p.getSaldo(), actual.getSaldo()))
                    .estado(firstNonNull(p.getEstado(), actual.getEstado()))
                    .customerId(firstNonNull(p.getCustomerId(), actual.getCustomerId()))
                    .build();

            return repo.save(merged);
        }).doOnSuccess(u -> log.info("[account] actualizada numero={}", u.getNumero()));
    }

    @Override
    public Mono<Void> delete(String accountNumber) {
        return getByNumber(accountNumber)
                .flatMap(acc -> repo.deleteByNumber(acc.getNumero()))
                .then()
                .doOnSuccess(v -> log.info("[account] eliminada numero={}", accountNumber));
    }
}
