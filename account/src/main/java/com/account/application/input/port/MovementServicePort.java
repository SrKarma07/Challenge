package com.account.application.input.port;

import com.account.domain.model.Movement;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface MovementServicePort {
    Flux<Movement> list();
    Mono<Movement> getById(String movementId);
    Mono<Movement> create(Movement m, String idempotencyKey); // o sin idempotencyKey si no usas
    Mono<Movement> update(String movementId, Movement patch);
    Mono<Void> delete(String movementId);
    Flux<Movement> listByAccountBetween(String accountNumber, java.time.LocalDate from, java.time.LocalDate to);

}
