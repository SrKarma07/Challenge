package com.account.infraestructure.input.adapter.rest.controller;

import com.account.application.input.port.MovementServicePort;
import com.account.infraestructure.input.adapter.rest.dto.MovementCreateRequest;
import com.account.infraestructure.input.adapter.rest.dto.MovementResponse;
import com.account.infraestructure.input.adapter.rest.dto.MovementUpdateRequest;
import com.account.infraestructure.input.adapter.rest.mapper.MovementControllerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MovementController {

    private final MovementServicePort service;
    private final MovementControllerMapper mapper;

    @PostMapping("/movements")
    public Mono<ResponseEntity<MovementResponse>> createMovement(
            @RequestBody Mono<MovementCreateRequest> movementCreateRequest,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey
    ) {
        return movementCreateRequest
                .map(mapper::toDomain)
                .flatMap(req -> service.create(req, idempotencyKey))
                .map(mapper::toResponse)
                .map(r -> ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(r));
    }

    @GetMapping("/movements")
    public Mono<ResponseEntity<Flux<MovementResponse>>> listMovements(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "50") Integer size,
            @RequestParam(name = "accountNumber", required = false) String accountNumber,
            @RequestParam(name = "dateFrom", required = false) LocalDate dateFrom,
            @RequestParam(name = "dateTo", required = false) LocalDate dateTo
    ) {
        LocalDate f = (dateFrom != null) ? dateFrom : LocalDate.MIN;
        LocalDate t = (dateTo != null) ? dateTo : LocalDate.MAX;

        Flux<MovementResponse> body = service
                .listByAccountBetween(accountNumber, f, t)
                .map(mapper::toResponse);

        return Mono.just(ResponseEntity.ok(body));
    }

    @GetMapping("/movements/{id}")
    public Mono<ResponseEntity<MovementResponse>> getMovement(@PathVariable("id") String id) {
        return service.getById(id)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok);
    }

    @PutMapping("/movements/{id}")
    public Mono<ResponseEntity<MovementResponse>> updateMovement(
            @PathVariable("id") String id,
            @RequestBody Mono<MovementUpdateRequest> movementUpdateRequest
    ) {
        return movementUpdateRequest
                .map(mapper::toPatch)
                .flatMap(patch -> service.update(id, patch))
                .map(mapper::toResponse)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/movements/{id}")
    public Mono<ResponseEntity<Void>> deleteMovement(@PathVariable("id") String id) {
        return service.delete(id).thenReturn(ResponseEntity.noContent().build());
    }
}
