package com.customer.infraestructure.input.adapter.rest.controller;

import com.customer.application.input.port.CustomerServicePort;
import com.customer.infraestructure.input.adapter.rest.api.CustomersApi;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerCreateRequest;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerDeleteResponse;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerResponse;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerUpdateRequest;
import com.customer.infraestructure.input.adapter.rest.mapper.CustomerControllerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CustomerController implements CustomersApi {

    private final CustomerServicePort service;
    private final CustomerControllerMapper mapper;

    @Override
    public Mono<ResponseEntity<Flux<CustomerResponse>>> listCustomers(
            Integer page,
            Integer size,
            ServerWebExchange exchange
    ) {
        log.info("|-> [controller] listCustomers start page={} size={}", page, size);
        Flux<CustomerResponse> body = service.list().map(mapper::toResponse);
        return Mono.just(ResponseEntity.ok(body))
                .doOnSuccess(r -> log.info("<-| [controller] listCustomers finished successfully"))
                .doOnError(e -> log.error("<-| [controller] listCustomers finished with error: {}", e.getMessage()));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> createCustomer(
            Mono<CustomerCreateRequest> customerCreateRequest,
            ServerWebExchange exchange
    ) {
        log.info("|-> [controller] createCustomer start");
        return customerCreateRequest
                .map(mapper::toDomain)
                .flatMap(service::create)
                .map(mapper::toResponse)
                .map(body -> ResponseEntity.status(HttpStatus.CREATED).body(body))
                .doOnSuccess(r -> log.info("<-| [controller] createCustomer finished successfully"))
                .doOnError(e -> log.error("<-| [controller] createCustomer finished with error: {}", e.getMessage()));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> getCustomer(
            String id,
            ServerWebExchange exchange
    ) {
        log.info("|-> [controller] getCustomer start id={}", id);
        return service.getById(id)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .doOnSuccess(r -> log.info("<-| [controller] getCustomer finished successfully"))
                .doOnError(e -> log.error("<-| [controller] getCustomer finished with error: {}", e.getMessage()));
    }

    @Override
    public Mono<ResponseEntity<CustomerResponse>> updateCustomer(
            String id,
            Mono<CustomerUpdateRequest> customerUpdateRequest,
            ServerWebExchange exchange
    ) {
        log.info("|-> [controller] updateCustomer start id={}", id);
        return customerUpdateRequest
                .map(mapper::toPartial)
                .flatMap(patch -> service.update(id, patch))
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .doOnSuccess(r -> log.info("<-| [controller] updateCustomer finished successfully"))
                .doOnError(e -> log.error("<-| [controller] updateCustomer finished with error: {}", e.getMessage()));
    }

    @Override
    public Mono<ResponseEntity<CustomerDeleteResponse>> deleteCustomer(
            String id,
            ServerWebExchange exchange
    ) {
        log.info("|-> [controller] deleteCustomer start id={}", id);
        return service.delete(id)
                .thenReturn(
                        ResponseEntity.ok(
                                new CustomerDeleteResponse()
                                        .message("Customer deleted successfully")
                                        .id(id)
                                        .timestamp(OffsetDateTime.now())
                        )
                )
                .doOnSuccess(r -> log.info("<-| [controller] deleteCustomer finished successfully"))
                .doOnError(e -> log.error("<-| [controller] deleteCustomer finished with error: {}", e.getMessage()));
    }
}
