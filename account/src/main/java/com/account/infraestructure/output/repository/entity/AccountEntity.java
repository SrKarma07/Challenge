package com.account.infraestructure.output.repository.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Table("account")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class AccountEntity implements Persistable<String> {

    @Id
    @Column("numero")
    private String numero;               // PK natural

    @Column("tipo")
    private String tipo;

    @Column("saldo")
    private BigDecimal saldo;

    @Column("estado")
    private Boolean estado;

    @Column("customer_id")
    private UUID customerId;            // FK -> customer.id (UUID)

    @Transient
    private boolean isNew;              // <- flag para INSERT vs UPDATE

    @Override
    public String getId() {
        return this.numero;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}
