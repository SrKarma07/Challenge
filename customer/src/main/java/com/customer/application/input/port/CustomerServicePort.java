package com.customer.application.input.port;

import com.customer.domain.model.Customer;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface CustomerServicePort {

    Flux<Customer> list();

    Mono<Customer> getById(String id);

    Mono<Customer> create(Customer customer);

    Mono<Customer> update(String id, Customer patch);

    Mono<Void> delete(String id);
}
