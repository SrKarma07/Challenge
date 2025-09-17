package com.account.infraestructure.output.repository.reactive;

import com.account.infraestructure.output.repository.entity.AccountEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface AccountR2dbcRepository extends ReactiveCrudRepository<AccountEntity, String> {

    Flux<AccountEntity> findAllByCustomerId(String customerId);

    Mono<Boolean> existsByNumero(String numero);

    @Modifying
    @Query("UPDATE account SET saldo = :nuevoSaldo WHERE numero = :numero")
    Mono<Integer> updateSaldo(String numero, BigDecimal nuevoSaldo);
}
