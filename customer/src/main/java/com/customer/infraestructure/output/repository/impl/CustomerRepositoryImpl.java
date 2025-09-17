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
    private final TransactionalOperator tx; // <<— importante

    // ------- mapping -------
    private static PersonEntity toPersonEntity(Person p) {
        if (p == null) return null;
        return PersonEntity.builder()
                .nombre(p.getNombre())
                .genero(p.getGenero())
                .edad(p.getEdad())
                .identificacion(p.getIdentificacion())
                .direccion(p.getDireccion())
                .telefono(p.getTelefono())
                .build();
    }

    private static Customer toDomain(PersonEntity pe, CustomerEntity ce) {
        if (pe == null || ce == null) return null;
        return Customer.builder()
                .id(ce.getId() != null ? ce.getId().toString() : null)   // <-- cambio
                .person(Person.builder()
                        .nombre(pe.getNombre())
                        .genero(pe.getGenero())
                        .edad(pe.getEdad())
                        .identificacion(pe.getIdentificacion())
                        .direccion(pe.getDireccion())
                        .telefono(pe.getTelefono())
                        .build())
                .contrasena(ce.getContrasena())
                .estado(ce.getEstado())
                .build();
    }

    // -----------------------

    @Override
    public Flux<Customer> findAll() {
        // join manual: carga clientes y luego la persona por personId
        return customerRepo.findAll()
                .flatMap(ce -> personRepo.findById(ce.getPersonId())
                        .map(pe -> toDomain(pe, ce)));
    }

    @Override
    public Mono<Customer> findById(String id) {
        return customerRepo.findById(UUID.fromString(id))     // <-- cambio
                .flatMap(ce -> personRepo.findById(ce.getPersonId())
                        .map(pe -> toDomain(pe, ce)));
    }

    @Override
    public Mono<Boolean> existsByIdentificacion(String identificacion) {
        return personRepo.existsByIdentificacion(identificacion);
    }

    @Override
    public Mono<Customer> save(Customer c) {
        return Mono.defer(() -> {
            var pe = toPersonEntity(c.getPerson());

            Mono<PersonEntity> upsertPerson =
                    personRepo.findByIdentificacion(pe.getIdentificacion())
                            .switchIfEmpty(personRepo.save(pe))
                            .flatMap(existing -> {
                                existing.setNombre(pe.getNombre());
                                existing.setGenero(pe.getGenero());
                                existing.setEdad(pe.getEdad());
                                existing.setDireccion(pe.getDireccion());
                                existing.setTelefono(pe.getTelefono());
                                return personRepo.save(existing);
                            });

            return upsertPerson.flatMap(savedPe -> {
                UUID id = (c.getId() != null && !c.getId().isBlank())
                        ? UUID.fromString(c.getId())
                        : null;  // null => INSERT (DEFAULT uuid_generate_v4())

                var ce = CustomerEntity.builder()
                        .id(id)
                        .personId(savedPe.getPersonId())
                        .contrasena(c.getContrasena())
                        .estado(c.getEstado())
                        .build();

                return customerRepo.save(ce)
                        .map(savedCe -> toDomain(savedPe, savedCe));
            });
        }).as(tx::transactional);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return customerRepo.deleteById(UUID.fromString(id));  // <-- cambio
    }

}
