package com.account.application.input.port;

import com.account.domain.model.Account;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface AccountServicePort {
    Flux<Account> list(String customerId);
    Mono<Account> getByNumber(String accountNumber);
    Mono<Account> create(Account a);
    Mono<Account> update(String accountNumber, Account patch);
    Mono<Void> delete(String accountNumber);
}
