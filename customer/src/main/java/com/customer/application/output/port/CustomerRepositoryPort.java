package com.customer.application.output.port;

import com.customer.domain.model.Customer;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerRepositoryPort {

    Flux<Customer> findAll();

    Mono<Customer> findById(String id);

    Mono<Boolean> existsByIdentificacion(String identificacion);

    Mono<Customer> save(Customer c);

    Mono<Void> deleteById(String id);
}
