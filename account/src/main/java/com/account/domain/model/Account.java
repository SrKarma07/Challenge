package com.account.domain.model;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder(toBuilder = true)
public class Account {
    private String number;
    private String type;

    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;
    private Boolean state;
    private String customerId;
}
