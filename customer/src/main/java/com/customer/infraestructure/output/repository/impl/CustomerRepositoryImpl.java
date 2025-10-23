package com.customer.infraestructure.output.repository.impl;

import com.customer.application.output.port.CustomerRepositoryPort;
import com.customer.domain.model.Customer;
import com.customer.domain.model.Person;
import com.customer.infraestructure.output.repository.entity.CustomerEntity;
import com.customer.infraestructure.output.repository.entity.PersonEntity;
import com.customer.infraestructure.output.repository.reactive.CustomerR2dbcRepository;
import com.customer.infraestructure.output.repository.reactive.PersonR2dbcRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepositoryPort {

    private final PersonR2dbcRepository personRepo;
    private final CustomerR2dbcRepository customerRepo;
    private final TransactionalOperator tx;

    private static PersonEntity toPersonEntity(Person p) {
        if (p == null) return null;
        return PersonEntity.builder()
                .name(p.getName())
                .gender(p.getGender())
                .age(p.getAge())
                .identification(p.getIdentification())
                .address(p.getAddress())
                .phoneNumber(p.getPhoneNumber())
                .build();
    }

    private static Customer toDomain(PersonEntity pe, CustomerEntity ce) {
        if (pe == null || ce == null) return null;
        return Customer.builder()
                .id(ce.getId() != null ? ce.getId().toString() : null)
                .person(Person.builder()
                        .name(pe.getName())
                        .gender(pe.getGender())
                        .age(pe.getAge())
                        .identification(pe.getIdentification())
                        .address(pe.getAddress())
                        .phoneNumber(pe.getPhoneNumber())
                        .build())
                .password(ce.getPassword())
                .state(ce.getState())
                .build();
    }


    @Override
    public Flux<Customer> findAll() {
        return customerRepo.findAll()
                .flatMap(ce -> personRepo.findById(ce.getPersonId())
                        .map(pe -> toDomain(pe, ce)));
    }

    @Override
    public Mono<Customer> findById(String id) {
        return customerRepo.findById(UUID.fromString(id))
                .flatMap(ce -> personRepo.findById(ce.getPersonId())
                        .map(pe -> toDomain(pe, ce)));
    }

    @Override
    public Mono<Boolean> existsByIdentification(String identification) {
        return personRepo.existsByIdentification(identification);
    }

    @Override
    public Mono<Customer> save(Customer c) {
        return Mono.defer(() -> {
            var pe = toPersonEntity(c.getPerson());

            Mono<PersonEntity> upsertPerson =
                    personRepo.findByIdentification(pe.getIdentification())
                            .switchIfEmpty(personRepo.save(pe))
                            .flatMap(existing -> {
                                existing.setName(pe.getName());
                                existing.setGender(pe.getGender());
                                existing.setAge(pe.getAge());
                                existing.setAddress(pe.getAddress());
                                existing.setPhoneNumber(pe.getPhoneNumber());
                                return personRepo.save(existing);
                            });

            return upsertPerson.flatMap(savedPe -> {
                UUID id = (c.getId() != null && !c.getId().isBlank())
                        ? UUID.fromString(c.getId())
                        : null;

                var ce = CustomerEntity.builder()
                        .id(id)
                        .personId(savedPe.getPersonId())
                        .password(c.getPassword())
                        .state(c.getState())
                        .build();

                return customerRepo.save(ce)
                        .map(savedCe -> toDomain(savedPe, savedCe));
            });
        }).as(tx::transactional);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return customerRepo.deleteById(UUID.fromString(id));
    }

}
