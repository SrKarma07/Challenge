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
                .switchIfEmpty(Mono.error(new NotFoundException("Account", "number=" + accountNumber)));
    }

    @Override
    public Mono<Account> create(Account a) {
        Objects.requireNonNull(a, "account cannot be null");
        return repo.existsByNumber(a.getNumber())
                .flatMap(exists -> exists
                        ? Mono.error(new BusinessRuleException("The account number already exists"))
                        : repo.save(a))
                .doOnSuccess(saved -> log.info("[account] created number={}", saved.getNumber()));
    }

    @Override
    public Mono<Account> update(String accountNumber, Account patch) {
        return getByNumber(accountNumber).flatMap(actual -> {
            var p = patch != null ? patch : Account.builder().build();

            var merged = Account.builder()
                    .number(actual.getNumber())
                    .type(firstNonNull(p.getType(), actual.getType()))
                    .balance(firstNonNull(p.getBalance(), actual.getBalance()))
                    .state(firstNonNull(p.getState(), actual.getState()))
                    .customerId(firstNonNull(p.getCustomerId(), actual.getCustomerId()))
                    .build();

            return repo.save(merged);
        }).doOnSuccess(u -> log.info("[account] update number={}", u.getNumber()));
    }

    @Override
    public Mono<Void> delete(String accountNumber) {
        return getByNumber(accountNumber)
                .flatMap(acc -> repo.deleteByNumber(acc.getNumber()))
                .then()
                .doOnSuccess(v -> log.info("[account] deleted number={}", accountNumber));
    }
}
