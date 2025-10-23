package com.account.application.output.port;

import com.account.domain.model.Account;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AccountRepositoryPort {
    Flux<Account> findAll();
    Mono<Account> findByNumber(String number);
    Flux<Account> findByCustomerId(String customerId);
    Mono<Boolean> existsByNumber(String number);
    Mono<Account> save(Account a);
    Mono<Void> deleteByNumber(String number);
    Mono<Integer> updateBalance(String number, java.math.BigDecimal newBalance);

}
