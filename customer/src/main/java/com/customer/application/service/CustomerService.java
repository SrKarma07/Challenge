package com.customer.application.service;

import com.customer.application.input.port.CustomerServicePort;
import com.customer.application.output.port.CustomerRepositoryPort;
import com.customer.domain.exception.BusinessRuleException;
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

    @Override public Flux<Customer> list() { return repo.findAll(); }

    @Override public Mono<Customer> getById(String id) {
        return repo.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundException("Cliente", "id=" + id)));
    }

    @Override
    public Mono<Customer> create(Customer c) {
        //c.setId(null);

        return repo.existsByIdentificacion(c.getPerson().getIdentificacion())
                .flatMap(exists -> exists
                        ? Mono.error(new BusinessRuleException("Identificación ya registrada"))
                        : repo.save(c))
                .doOnSuccess(saved -> log.info("[customer] creado id={}", saved.getId()));
    }

    @Override public Mono<Customer> update(String id, Customer patch) {
        return getById(id).flatMap(actual -> {
            var p = patch != null ? patch : Customer.builder().build();
            var personPatch = p.getPerson();

            var merged = Customer.builder()
                    .id(actual.getId())
                    .person(Person.builder()
                            .nombre(firstNonNull(personPatch != null ? personPatch.getNombre() : null, actual.getPerson().getNombre()))
                            .genero(firstNonNull(personPatch != null ? personPatch.getGenero() : null, actual.getPerson().getGenero()))
                            .edad(firstNonNull(personPatch != null ? personPatch.getEdad() : null, actual.getPerson().getEdad()))
                            .identificacion(firstNonNull(personPatch != null ? personPatch.getIdentificacion() : null, actual.getPerson().getIdentificacion()))
                            .direccion(firstNonNull(personPatch != null ? personPatch.getDireccion() : null, actual.getPerson().getDireccion()))
                            .telefono(firstNonNull(personPatch != null ? personPatch.getTelefono() : null, actual.getPerson().getTelefono()))
                            .build())
                    .contrasena(firstNonNull(p.getContrasena(), actual.getContrasena()))
                    .estado(firstNonNull(p.getEstado(), actual.getEstado()))
                    .build();

            return repo.save(merged);
        }).doOnSuccess(u -> log.info("[customer] actualizado id={}", u.getId()));
    }

    @Override public Mono<Void> delete(String id) {
        return getById(id)
                .flatMap(c -> repo.deleteById(c.getId()))
                .doOnSuccess(v -> log.info("[customer] eliminado id={}", id));
    }
}
