package com.account.domain.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class Movement {
    private String id;
    private String accountNumber;
    private LocalDate date;
    private String type;
    private BigDecimal value;
    private BigDecimal balance;
    private String detail;
    private String idempotencyKey;
}
