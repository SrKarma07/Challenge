package com.account.application.output.port;

import com.account.domain.model.Movement;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface MovementRepositoryPort {
    Flux<Movement> findAll();
    Mono<Movement> findById(String id);
    Mono<Movement> save(Movement m);
    Mono<Void> deleteById(String id);
    Flux<Movement> findByAccount(String accountNumber);
    Flux<Movement> findByAccountAndDateRange(String accountNumber, java.time.LocalDate from, java.time.LocalDate to);
    // opcional:
    Mono<Movement> findFirstByIdempotencyKey(String idempotencyKey);

}
