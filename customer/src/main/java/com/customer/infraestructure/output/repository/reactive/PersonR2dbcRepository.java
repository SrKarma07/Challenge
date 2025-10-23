package com.customer.infraestructure.output.repository.reactive;

import com.customer.infraestructure.output.repository.entity.PersonEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PersonR2dbcRepository extends ReactiveCrudRepository<PersonEntity, Long> {
    Mono<Boolean> existsByIdentification(String identification);
    Mono<PersonEntity> findByIdentification(String identification);
}
