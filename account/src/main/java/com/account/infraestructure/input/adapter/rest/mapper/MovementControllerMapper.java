package com.account.infraestructure.input.adapter.rest.mapper;

import com.account.domain.model.Movement;
import com.account.infraestructure.input.adapter.rest.dto.MovementCreateRequest;
import com.account.infraestructure.input.adapter.rest.dto.MovementResponse;
import com.account.infraestructure.input.adapter.rest.dto.MovementUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface MovementControllerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accountNumber", source = "numeroCuenta")
    @Mapping(target = "fecha", source = "fecha")
    @Mapping(target = "tipo", source = "tipo")
    @Mapping(target = "valor", source = "valor")
    @Mapping(target = "saldo", ignore = true) // lo calcula el service
    @Mapping(target = "detalle", source = "detalle")
    @Mapping(target = "idempotencyKey", ignore = true)
    Movement toDomain(MovementCreateRequest req);

    // Patch desde DTO de update
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accountNumber", ignore = true)
    @Mapping(target = "saldo", ignore = true)
    @Mapping(target = "idempotencyKey", ignore = true)
    Movement toPatch(MovementUpdateRequest req);

    @Mapping(target = "numeroCuenta", source = "accountNumber")
    @Mapping(target = "saldo", source = "saldo")
    MovementResponse toResponse(Movement m);
}
