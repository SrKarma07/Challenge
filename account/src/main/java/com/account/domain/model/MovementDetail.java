package com.account.domain.model;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MovementDetail {
    private LocalDate date;
    private String type;
    private BigDecimal value;
    private BigDecimal balance;
}
