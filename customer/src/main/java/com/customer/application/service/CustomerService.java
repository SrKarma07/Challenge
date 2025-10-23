package com.customer.application.service;

import com.customer.application.input.port.CustomerServicePort;
import com.customer.application.output.port.CustomerRepositoryPort;
import com.customer.domain.exception.DuplicateIdentificationException;
import com.customer.domain.exception.InvalidRequestException;
import com.customer.domain.exception.NotFoundException;
import com.customer.domain.model.Customer;
import com.customer.domain.model.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.apache.commons.lang3.ObjectUtils.firstNonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService implements CustomerServicePort {

    private final CustomerRepositoryPort repo;

    @Override
    public Flux<Customer> list() {
        return repo.findAll();
    }

    @Override
    public Mono<Customer> getById(String id) {
        return repo.findById(id)
                .switchIfEmpty(Mono.error(NotFoundException.customerById(id)));
    }

    @Override
    public Mono<Customer> create(Customer c) {
        if (c == null) {
            return Mono.error(new InvalidRequestException("Customer body cannot be null"));
        }
        if (c.getPerson() == null) {
            return Mono.error(InvalidRequestException.fieldMissing("person"));
        }
        if (c.getPerson().getIdentification() == null || c.getPerson().getIdentification().isBlank()) {
            return Mono.error(InvalidRequestException.fieldMissing("person.identification"));
        }
        if (c.getPassword() == null || c.getPassword().isBlank()) {
            return Mono.error(InvalidRequestException.fieldMissing("password"));
        }
        if (c.getState() == null) {
            return Mono.error(InvalidRequestException.fieldMissing("state"));
        }

        return repo.existsByIdentification(c.getPerson().getIdentification())
                .flatMap(exists -> exists
                        ? Mono.error(new DuplicateIdentificationException(c.getPerson().getIdentification()))
                        : repo.save(c))
                .doOnSuccess(saved -> log.info("[customer] created id={}", saved.getId()));
    }

    @Override
    public Mono<Customer> update(String id, Customer patch) {
        return getById(id).flatMap(actual -> {
            var p = patch != null ? patch : Customer.builder().build();
            var personPatch = p.getPerson();

            var merged = Customer.builder()
                    .id(actual.getId())
                    .person(Person.builder()
                            .name(firstNonNull(personPatch != null ? personPatch.getName() : null, actual.getPerson().getName()))
                            .gender(firstNonNull(personPatch != null ? personPatch.getGender() : null, actual.getPerson().getGender()))
                            .age(firstNonNull(personPatch != null ? personPatch.getAge() : null, actual.getPerson().getAge()))
                            .identification(firstNonNull(personPatch != null ? personPatch.getIdentification() : null, actual.getPerson().getIdentification()))
                            .address(firstNonNull(personPatch != null ? personPatch.getAddress() : null, actual.getPerson().getAddress()))
                            .phoneNumber(firstNonNull(personPatch != null ? personPatch.getPhoneNumber() : null, actual.getPerson().getPhoneNumber()))
                            .build())
                    .password(firstNonNull(p.getPassword(), actual.getPassword()))
                    .state(firstNonNull(p.getState(), actual.getState()))
                    .build();

            return repo.save(merged);
        }).doOnSuccess(u -> log.info("[customer] update id={}", u.getId()));
    }

    @Override
    public Mono<Void> delete(String id) {
        return getById(id)
                .flatMap(c -> repo.deleteById(c.getId()))
                .doOnSuccess(v -> log.info("[customer] deleted id={}", id));
    }
}
