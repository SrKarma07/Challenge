package com.account.application.output.port;

import com.account.domain.model.Account;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface AccountRepositoryPort {
    Flux<Account> findAll();
    Mono<Account> findByNumber(String numero);
    Flux<Account> findByCustomerId(String customerId);
    Mono<Boolean> existsByNumber(String numero);
    Mono<Account> save(Account a);
    Mono<Void> deleteByNumber(String numero);
    Mono<Integer> updateSaldo(String numero, java.math.BigDecimal nuevoSaldo);

}
