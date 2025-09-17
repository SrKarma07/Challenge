package com.account.application.service;

import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.model.Account;
import com.account.domain.model.AccountStatement;
import com.account.domain.model.Movement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
                .numero("001-XYZ")
                .tipo("Ahorro")
                .estado(true)
                .saldo(new BigDecimal("1200.00"))
                .customerId("C1")
                .build();

        acc2 = Account.builder()
                .numero("002-ABC")
                .tipo("Corriente")
                .estado(true)
                .saldo(new BigDecimal("500.00"))
                .customerId("C1")
                .build();

        from = LocalDate.of(2024, 1, 1);
        to   = LocalDate.of(2024, 12, 31);
    }

    @Test
    void getAccountStatement_ok_maps_accounts_and_movements() {
        // given: cuentas del cliente
        when(accountRepo.findByCustomerId("C1"))
                .thenReturn(Flux.just(acc1, acc2));

        // y movimientos por cuenta dentro del rango
        when(movementRepo.findByAccountAndDateRange("001-XYZ", from, to))
                .thenReturn(Flux.just(
                        Movement.builder()
                                .id("m1")
                                .accountNumber("001-XYZ")
                                .fecha(LocalDate.of(2024, 6, 10))
                                .tipo("Deposito")
                                .valor(new BigDecimal("300.00"))
                                .saldo(new BigDecimal("1500.00"))
                                .build(),
                        Movement.builder()
                                .id("m2")
                                .accountNumber("001-XYZ")
                                .fecha(LocalDate.of(2024, 7, 1))
                                .tipo("Retiro")
                                .valor(new BigDecimal("100.00"))
                                .saldo(new BigDecimal("1400.00"))
                                .build()
                ));

        when(movementRepo.findByAccountAndDateRange("002-ABC", from, to))
                .thenReturn(Flux.just(
                        Movement.builder()
                                .id("m3")
                                .accountNumber("002-ABC")
                                .fecha(LocalDate.of(2024, 3, 5))
                                .tipo("Deposito")
                                .valor(new BigDecimal("500.00"))
                                .saldo(new BigDecimal("500.00"))
                                .build()
                ));

        // when + then
        StepVerifier.create(service.getAccountStatement("C1", from, to))
                .assertNext(stmt -> {
                    assertEquals("C1", stmt.getCustomerId());
                    assertEquals(from, stmt.getFechaDesde());
                    assertEquals(to, stmt.getFechaHasta());
                    assertNotNull(stmt.getCuentas());
                    assertEquals(2, stmt.getCuentas().size());

                    // cuenta 1
                    var s1 = stmt.getCuentas().stream()
                            .filter(s -> "001-XYZ".equals(s.getCuentaNumero()))
                            .findFirst().orElseThrow();
                    assertEquals("Ahorro", s1.getTipo());
                    assertTrue(s1.getEstado());
                    assertEquals(new BigDecimal("1200.00"), s1.getSaldo());
                    assertNotNull(s1.getMovimientos());
                    assertEquals(2, s1.getMovimientos().size());
                    assertEquals(LocalDate.of(2024, 6, 10), s1.getMovimientos().get(0).getFecha());
                    assertEquals("Deposito", s1.getMovimientos().get(0).getTipo());
                    assertEquals(new BigDecimal("300.00"), s1.getMovimientos().get(0).getValor());
                    assertEquals(new BigDecimal("1500.00"), s1.getMovimientos().get(0).getSaldo());

                    // cuenta 2
                    var s2 = stmt.getCuentas().stream()
                            .filter(s -> "002-ABC".equals(s.getCuentaNumero()))
                            .findFirst().orElseThrow();
                    assertEquals("Corriente", s2.getTipo());
                    assertTrue(s2.getEstado());
                    assertEquals(new BigDecimal("500.00"), s2.getSaldo());
                    assertNotNull(s2.getMovimientos());
                    assertEquals(1, s2.getMovimientos().size());
                    assertEquals(LocalDate.of(2024, 3, 5), s2.getMovimientos().get(0).getFecha());
                    assertEquals("Deposito", s2.getMovimientos().get(0).getTipo());
                    assertEquals(new BigDecimal("500.00"), s2.getMovimientos().get(0).getValor());
                    assertEquals(new BigDecimal("500.00"), s2.getMovimientos().get(0).getSaldo());
                })
                .verifyComplete();
    }

    @Test
    void getAccountStatement_ok_when_customer_has_no_accounts_returns_empty_list() {
        // given: sin cuentas
        when(accountRepo.findByCustomerId("C-EMPTY"))
                .thenReturn(Flux.empty());

        // when + then
        StepVerifier.create(service.getAccountStatement("C-EMPTY", from, to))
                .assertNext(stmt -> {
                    assertEquals("C-EMPTY", stmt.getCustomerId());
                    assertEquals(from, stmt.getFechaDesde());
                    assertEquals(to, stmt.getFechaHasta());
                    assertNotNull(stmt.getCuentas());
                    assertTrue(stmt.getCuentas().isEmpty());
                })
                .verifyComplete();


        org.mockito.Mockito.verifyNoInteractions(movementRepo);
    }

}
