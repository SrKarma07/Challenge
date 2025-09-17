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
                .numero(a.getNumero())
                .tipo(a.getTipo())
                .saldo(a.getSaldo())
                .estado(a.getEstado())
                .customerId(a.getCustomerId() != null ? UUID.fromString(a.getCustomerId()) : null)
                .build();
    }

    private static Account toDomain(AccountEntity e) {
        if (e == null) return null;
        return Account.builder()
                .numero(e.getNumero())
                .tipo(e.getTipo())
                .saldo(e.getSaldo())
                .estado(e.getEstado())
                .customerId(e.getCustomerId() != null ? e.getCustomerId().toString() : null)
                .build();
    }

    @Override public Flux<Account> findAll() {
        return accountRepo.findAll().map(AccountRepositoryImpl::toDomain);
    }

    @Override public Mono<Account> findByNumber(String numero) {
        return accountRepo.findById(numero).map(AccountRepositoryImpl::toDomain);
    }

    @Override public Flux<Account> findByCustomerId(String customerId) {
        return accountRepo.findAllByCustomerId(customerId).map(AccountRepositoryImpl::toDomain);
    }

    @Override public Mono<Boolean> existsByNumber(String numero) {
        return accountRepo.existsById(numero);
    }

    @Override
    public Mono<Account> save(Account a) {
        AccountEntity base = toEntity(a);
        // Decide INSERT vs UPDATE
        return accountRepo.existsById(a.getNumero())
                .flatMap(exists -> {
                    base.setNew(!exists); // true -> INSERT, false -> UPDATE
                    return accountRepo.save(base);
                })
                .map(AccountRepositoryImpl::toDomain)
                .as(tx::transactional);
    }

    @Override public Mono<Void> deleteByNumber(String numero) {
        return accountRepo.deleteById(numero).as(tx::transactional);
    }

    @Override public Mono<Integer> updateSaldo(String numero, BigDecimal nuevoSaldo) {
        return accountRepo.updateSaldo(numero, nuevoSaldo).as(tx::transactional);
    }
}
