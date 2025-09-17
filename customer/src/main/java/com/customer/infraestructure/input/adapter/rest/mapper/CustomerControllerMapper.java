package com.customer.infraestructure.input.adapter.rest.mapper;

import com.customer.domain.model.Customer;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerCreateRequest;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerResponse;
import com.customer.infraestructure.input.adapter.rest.dto.CustomerUpdateRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface CustomerControllerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "person.nombre",          source = "nombre")
    @Mapping(target = "person.genero",          source = "genero")
    @Mapping(target = "person.edad",            source = "edad")
    @Mapping(target = "person.identificacion",  source = "identificacion")
    @Mapping(target = "person.direccion",       source = "direccion")
    @Mapping(target = "person.telefono",        source = "telefono")
    @Mapping(target = "contrasena",             source = "contrasena")
    @Mapping(target = "estado",                 source = "estado")
    Customer toDomain(CustomerCreateRequest dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "person.nombre",          source = "nombre")
    @Mapping(target = "person.genero",          source = "genero")
    @Mapping(target = "person.edad",            source = "edad")
    @Mapping(target = "person.identificacion",  source = "identificacion")
    @Mapping(target = "person.direccion",       source = "direccion")
    @Mapping(target = "person.telefono",        source = "telefono")
    @Mapping(target = "contrasena",             source = "contrasena")
    @Mapping(target = "estado",                 source = "estado")
    Customer toPartial(CustomerUpdateRequest request);

    @Mapping(target = "id",               source = "id")
    @Mapping(target = "nombre",           source = "person.nombre")
    @Mapping(target = "genero",           source = "person.genero")
    @Mapping(target = "edad",             source = "person.edad")
    @Mapping(target = "identificacion",   source = "person.identificacion")
    @Mapping(target = "direccion",        source = "person.direccion")
    @Mapping(target = "telefono",         source = "person.telefono")
    @Mapping(target = "estado",           source = "estado")
    CustomerResponse toResponse(Customer domain);
}
