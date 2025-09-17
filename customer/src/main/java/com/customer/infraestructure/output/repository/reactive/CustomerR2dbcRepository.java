package com.customer.infraestructure.output.repository.reactive;

import com.customer.infraestructure.output.repository.entity.CustomerEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface CustomerR2dbcRepository
        extends ReactiveCrudRepository<CustomerEntity, UUID> { }
