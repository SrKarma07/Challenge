package com.account.infraestructure.output.repository.impl;

import com.account.application.output.port.AccountRepositoryPort;
import com.account.domain.model.Account;
import com.account.infraestructure.output.repository.entity.AccountEntity;
import com.account.infraestructure.output.repository.reactive.AccountR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepositoryPort {

    private final AccountR2dbcRepository accountRepo;
    private final TransactionalOperator tx;

    private static AccountEntity toEntity(Account a) {
        if (a == null) return null;
        return AccountEntity.builder()
                .number(a.getNumber())
                .type(a.getType())
                .balance(a.getBalance())
                .state(a.getState())
                .customerId(a.getCustomerId() != null ? UUID.fromString(a.getCustomerId()) : null)
                .build();
    }

    private static Account toDomain(AccountEntity e) {
        if (e == null) return null;
        return Account.builder()
                .number(e.getNumber())
                .type(e.getType())
                .balance(e.getBalance())
                .state(e.getState())
                .customerId(e.getCustomerId() != null ? e.getCustomerId().toString() : null)
                .build();
    }

    @Override public Flux<Account> findAll() {
        return accountRepo.findAll().map(AccountRepositoryImpl::toDomain);
    }

    @Override public Mono<Account> findByNumber(String number) {
        return accountRepo.findById(number).map(AccountRepositoryImpl::toDomain);
    }

    @Override public Flux<Account> findByCustomerId(String customerId) {
        return accountRepo.findAllByCustomerId(customerId).map(AccountRepositoryImpl::toDomain);
    }

    @Override public Mono<Boolean> existsByNumber(String number) {
        return accountRepo.existsById(number);
    }

    @Override
    public Mono<Account> save(Account a) {
        AccountEntity base = toEntity(a);
        return accountRepo.existsById(a.getNumber())
                .flatMap(exists -> {
                    base.setNew(!exists); // true -> INSERT, false -> UPDATE
                    return accountRepo.save(base);
                })
                .map(AccountRepositoryImpl::toDomain)
                .as(tx::transactional);
    }

    @Override public Mono<Void> deleteByNumber(String number) {
        return accountRepo.deleteById(number).as(tx::transactional);
    }

    @Override public Mono<Integer> updateBalance(String number, BigDecimal newBalance) {
        return accountRepo.updateBalance(number, newBalance).as(tx::transactional);
    }
}
