package com.account.infraestructure.input.adapter.rest.mapper;

import com.account.domain.model.Account;
import com.account.infraestructure.input.adapter.rest.dto.AccountCreateRequest;
import com.account.infraestructure.input.adapter.rest.dto.AccountResponse;
import com.account.infraestructure.input.adapter.rest.dto.AccountUpdateRequest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface AccountControllerMapper {

    // Create: request.numeroCuenta -> domain.numero
    //         request.saldoInicial -> domain.saldo
    @Mapping(target = "numero",      source = "numeroCuenta")
    @Mapping(target = "tipo",        source = "tipo")
    @Mapping(target = "saldo",       source = "saldoInicial")
    @Mapping(target = "estado",      source = "estado")
    @Mapping(target = "customerId",  source = "customerId")
    Account toDomain(AccountCreateRequest req);

    // Update parcial: solo permitimos tipo/estado (como definiste en el contrato)
    // Ignoramos numero/saldo/customerId para que no se sobreescriban.
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "tipo",        source = "tipo")
    @Mapping(target = "estado",      source = "estado")
    @Mapping(target = "numero",      ignore = true)
    @Mapping(target = "saldo",       ignore = true)
    @Mapping(target = "customerId",  ignore = true)
    Account toPatch(AccountUpdateRequest req);

    // Response: domain.numero -> response.numeroCuenta
    @Mapping(target = "numeroCuenta", source = "numero")
    @Mapping(target = "tipo",         source = "tipo")
    @Mapping(target = "estado",       source = "estado")
    @Mapping(target = "saldo",        source = "saldo")
    @Mapping(target = "customerId",   source = "customerId")
    AccountResponse toResponse(Account a);
}
