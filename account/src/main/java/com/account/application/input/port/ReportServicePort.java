package com.account.application.input.port;

import com.account.domain.model.AccountStatement;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

public interface ReportServicePort {
    Mono<AccountStatement> getAccountStatement(String customerId, java.time.LocalDate from, java.time.LocalDate to);

}
