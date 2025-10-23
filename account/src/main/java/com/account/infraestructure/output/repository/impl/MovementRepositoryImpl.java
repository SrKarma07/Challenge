package com.account.infraestructure.output.repository.impl;

import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.model.Movement;
import com.account.infraestructure.output.repository.entity.MovementEntity;
import com.account.infraestructure.output.repository.reactive.MovementR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MovementRepositoryImpl implements MovementRepositoryPort {

    private final MovementR2dbcRepository repo;
    private final TransactionalOperator tx;

    private static MovementEntity toEntity(Movement m) {
        if (m == null) return null;
        return MovementEntity.builder()
                .id(m.getId() != null ? UUID.fromString(m.getId()) : null)
                .accountNumber(m.getAccountNumber())
                .date(m.getDate())
                .type(m.getType())
                .value(m.getValue())
                .balance(m.getBalance())
                // .detalle(m.getDetalle())
                .idempotencyKey(m.getIdempotencyKey())
                .build();
    }

    private static Movement toDomain(MovementEntity e) {
        if (e == null) return null;
        return Movement.builder()
                .id(e.getId() != null ? e.getId().toString() : null)
                .accountNumber(e.getAccountNumber())
                .date(e.getDate())
                .type(e.getType())
                .value(e.getValue())
                .balance(e.getBalance())
                // .detalle(e.getDetalle())
                .idempotencyKey(e.getIdempotencyKey())
                .build();
    }

    @Override public Flux<Movement> findAll() {
        return repo.findAll().map(MovementRepositoryImpl::toDomain);
    }

    @Override public Mono<Movement> findById(String id) {
        return repo.findById(id).map(MovementRepositoryImpl::toDomain);
    }

    @Override public Mono<Movement> save(Movement m) {
        return repo.save(toEntity(m)).map(MovementRepositoryImpl::toDomain).as(tx::transactional);
    }

    @Override public Mono<Void> deleteById(String id) {
        return repo.deleteById(id).as(tx::transactional);
    }

    @Override public Flux<Movement> findByAccount(String accountNumber) {
        return repo.findAllByAccountNumberOrderByDateAsc(accountNumber)
                .map(MovementRepositoryImpl::toDomain);
    }

    @Override public Flux<Movement> findByAccountAndDateRange(String accountNumber, LocalDate from, LocalDate to) {
        return repo.findAllByAccountNumberAndDateBetweenOrderByDateAsc(accountNumber, from, to)
                .map(MovementRepositoryImpl::toDomain);
    }

    @Override
    public Mono<Movement> findFirstByIdempotencyKey(String idempotencyKey) {
        return repo.findFirstByIdempotencyKey(idempotencyKey).map(MovementRepositoryImpl::toDomain);
    }
}
