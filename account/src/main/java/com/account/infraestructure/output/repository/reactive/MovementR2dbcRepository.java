package com.account.infraestructure.output.repository.reactive;

import com.account.infraestructure.output.repository.entity.MovementEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface MovementR2dbcRepository extends ReactiveCrudRepository<MovementEntity, String> {

    Flux<MovementEntity> findAllByAccountNumberOrderByFechaAsc(String accountNumber);

    Flux<MovementEntity> findAllByAccountNumberAndFechaBetweenOrderByFechaAsc(
            String accountNumber, LocalDate from, LocalDate to
    );

    // Solo si usas idempotencia
    Mono<MovementEntity> findFirstByIdempotencyKey(String idempotencyKey);
}
