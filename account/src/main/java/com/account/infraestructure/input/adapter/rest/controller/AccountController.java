package com.account.infraestructure.input.adapter.rest.controller;

import com.account.application.input.port.AccountServicePort;
import com.account.infraestructure.input.adapter.rest.api.AccountsApi;
import com.account.infraestructure.input.adapter.rest.dto.AccountCreateRequest;
import com.account.infraestructure.input.adapter.rest.dto.AccountResponse;
import com.account.infraestructure.input.adapter.rest.dto.AccountUpdateRequest;
import com.account.infraestructure.input.adapter.rest.mapper.AccountControllerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccountController implements AccountsApi {

    private final AccountServicePort service;
    private final AccountControllerMapper mapper;

    @Override
    public Mono<ResponseEntity<Flux<AccountResponse>>> listAccounts(Integer page, Integer size, String customerId, ServerWebExchange exchange) {
        Flux<AccountResponse> body = service.list(customerId).map(mapper::toResponse);
        return Mono.just(ResponseEntity.ok(body));
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> createAccount(Mono<AccountCreateRequest> accountCreateRequest, ServerWebExchange exchange) {
        return accountCreateRequest
                .map(mapper::toDomain)
                .flatMap(service::create)
                .map(mapper::toResponse)
                .map(body -> ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(body));
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> getAccount(String number, ServerWebExchange exchange) {
        return service.getByNumber(number)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<AccountResponse>> updateAccount(String number, Mono<AccountUpdateRequest> accountUpdateRequest, ServerWebExchange exchange) {
        return accountUpdateRequest
                .map(mapper::toPatch)
                .flatMap(p -> service.update(number, p))
                .map(mapper::toResponse)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteAccount(String number, ServerWebExchange exchange) {
        return service.delete(number).thenReturn(ResponseEntity.noContent().build());
    }
}
