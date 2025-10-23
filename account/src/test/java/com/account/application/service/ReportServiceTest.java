package com.account.application.service;

import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.model.Account;
import com.account.domain.model.Movement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private AccountRepositoryPort accountRepo;

    @Mock
    private MovementRepositoryPort movementRepo;

    @InjectMocks
    private ReportService service;

    private Account acc1;
    private Account acc2;

    private LocalDate from;
    private LocalDate to;

    @BeforeEach
    void setUp() {
        acc1 = Account.builder()
                .number("001-XYZ")
                .type("Ahorro")
                .state(true)
                .balance(new BigDecimal("1200.00"))
                .customerId("C1")
                .build();

        acc2 = Account.builder()
                .number("002-ABC")
                .type("Corriente")
                .state(true)
                .balance(new BigDecimal("500.00"))
                .customerId("C1")
                .build();

        from = LocalDate.of(2024, 1, 1);
        to   = LocalDate.of(2024, 12, 31);
    }

    @Test
    void getAccountStatement_ok_maps_accounts_and_movements() {
        // given: accounts del cliente
        when(accountRepo.findByCustomerId("C1"))
                .thenReturn(Flux.just(acc1, acc2));

        // y movimientos por cuenta dentro del rango
        when(movementRepo.findByAccountAndDateRange("001-XYZ", from, to))
                .thenReturn(Flux.just(
                        Movement.builder()
                                .id("m1")
                                .accountNumber("001-XYZ")
                                .date(LocalDate.of(2024, 6, 10))
                                .type("Deposito")
                                .value(new BigDecimal("300.00"))
                                .balance(new BigDecimal("1500.00"))
                                .build(),
                        Movement.builder()
                                .id("m2")
                                .accountNumber("001-XYZ")
                                .date(LocalDate.of(2024, 7, 1))
                                .type("Retiro")
                                .value(new BigDecimal("100.00"))
                                .balance(new BigDecimal("1400.00"))
                                .build()
                ));

        when(movementRepo.findByAccountAndDateRange("002-ABC", from, to))
                .thenReturn(Flux.just(
                        Movement.builder()
                                .id("m3")
                                .accountNumber("002-ABC")
                                .date(LocalDate.of(2024, 3, 5))
                                .type("Deposito")
                                .value(new BigDecimal("500.00"))
                                .balance(new BigDecimal("500.00"))
                                .build()
                ));

        // when + then
        StepVerifier.create(service.getAccountStatement("C1", from, to))
                .assertNext(stmt -> {
                    assertEquals("C1", stmt.getCustomerId());
                    assertEquals(from, stmt.getDateFrom());
                    assertEquals(to, stmt.getDateTo());
                    assertNotNull(stmt.getAccounts());
                    assertEquals(2, stmt.getAccounts().size());

                    // cuenta 1
                    var s1 = stmt.getAccounts().stream()
                            .filter(s -> "001-XYZ".equals(s.getAccountNumber()))
                            .findFirst().orElseThrow();
                    assertEquals("Ahorro", s1.getType());
                    assertTrue(s1.getState());
                    assertEquals(new BigDecimal("1200.00"), s1.getBalance());
                    assertNotNull(s1.getMovements());
                    assertEquals(2, s1.getMovements().size());
                    assertEquals(LocalDate.of(2024, 6, 10), s1.getMovements().get(0).getDate());
                    assertEquals("Deposito", s1.getMovements().get(0).getType());
                    assertEquals(new BigDecimal("300.00"), s1.getMovements().get(0).getValue());
                    assertEquals(new BigDecimal("1500.00"), s1.getMovements().get(0).getBalance());

                    // cuenta 2
                    var s2 = stmt.getAccounts().stream()
                            .filter(s -> "002-ABC".equals(s.getAccountNumber()))
                            .findFirst().orElseThrow();
                    assertEquals("Corriente", s2.getType());
                    assertTrue(s2.getState());
                    assertEquals(new BigDecimal("500.00"), s2.getBalance());
                    assertNotNull(s2.getMovements());
                    assertEquals(1, s2.getMovements().size());
                    assertEquals(LocalDate.of(2024, 3, 5), s2.getMovements().get(0).getDate());
                    assertEquals("Deposito", s2.getMovements().get(0).getType());
                    assertEquals(new BigDecimal("500.00"), s2.getMovements().get(0).getValue());
                    assertEquals(new BigDecimal("500.00"), s2.getMovements().get(0).getBalance());
                })
                .verifyComplete();
    }

    @Test
    void getAccountStatement_ok_when_customer_has_no_accounts_returns_empty_list() {
        // given: sin accounts
        when(accountRepo.findByCustomerId("C-EMPTY"))
                .thenReturn(Flux.empty());

        // when + then
        StepVerifier.create(service.getAccountStatement("C-EMPTY", from, to))
                .assertNext(stmt -> {
                    assertEquals("C-EMPTY", stmt.getCustomerId());
                    assertEquals(from, stmt.getDateFrom());
                    assertEquals(to, stmt.getDateTo());
                    assertNotNull(stmt.getAccounts());
                    assertTrue(stmt.getAccounts().isEmpty());
                })
                .verifyComplete();


        org.mockito.Mockito.verifyNoInteractions(movementRepo);
    }

}
