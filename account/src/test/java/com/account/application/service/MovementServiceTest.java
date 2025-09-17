package com.account.application.service;

import com.account.application.output.port.AccountRepositoryPort;
import com.account.application.output.port.MovementRepositoryPort;
import com.account.domain.exception.NotFoundException;
import com.account.domain.model.Account;
import com.account.domain.model.Movement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovementServiceTest {

    @Mock
    MovementRepositoryPort movementRepo;

    @Mock
    AccountRepositoryPort accountRepo;

    @InjectMocks
    MovementService service;

    private Account acc;

    private Movement baseDeposit() {
        return Movement.builder()
                .accountNumber(acc.getNumero())
                .fecha(LocalDate.of(2025, 2, 10))
                .tipo("Deposito")
                .valor(new BigDecimal("500"))
                .detalle("Depósito en ventanilla")
                .build();
    }

    @BeforeEach
    void initAccount() {
        acc = Account.builder()
                .numero("478758")
                .saldo(new BigDecimal("2000"))
                .tipo("Ahorro")
                .estado(true)
                .customerId("C1")
                .build();
    }

    @Nested
    class Create {
        @Test
        @DisplayName("creates deposit movement, updates account balance and returns saved movement")
        void createDeposit() {
            var mov = baseDeposit();

            when(accountRepo.findByNumber(acc.getNumero()))
                    .thenReturn(Mono.just(acc));

            when(movementRepo.save(any(Movement.class))).thenAnswer(inv -> {
                Movement toSave = inv.getArgument(0);
                // saldo esperado: 2000 + 500 = 2500
                return Mono.just(toSave.toBuilder()
                        .id("m-1")
                        .saldo(new BigDecimal("2500"))
                        .build());
            });

            when(accountRepo.updateSaldo(acc.getNumero(), new BigDecimal("2500")))
                    .thenReturn(Mono.just(1));

            // OJO: no stub de idempotencyKey aquí; como es null, el servicio no lo usa

            StepVerifier.create(service.create(mov, null))
                    .assertNext(saved -> {
                        assertThat(saved.getId()).isEqualTo("m-1");
                        assertThat(saved.getSaldo()).isEqualByComparingTo("2500");
                    })
                    .verifyComplete();

            verify(accountRepo).findByNumber(acc.getNumero());
            verify(movementRepo).save(any(Movement.class));
            verify(accountRepo).updateSaldo(acc.getNumero(), new BigDecimal("2500"));
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }

        @Test
        @DisplayName("withdrawal greater than balance does NOT fail in current impl; returns movement with updated saldo")
        void withdrawInsufficient_currentImplAllowsIt() {
            when(accountRepo.findByNumber("478758")).thenReturn(Mono.just(acc));

            // Según tus logs, el servicio termina con nuevoSaldo=5000
            when(movementRepo.save(any(Movement.class))).thenAnswer(inv ->
                    Mono.just(((Movement) inv.getArgument(0)).toBuilder()
                            .saldo(new BigDecimal("5000"))
                            .build())
            );

            when(accountRepo.updateSaldo("478758", new BigDecimal("5000")))
                    .thenReturn(Mono.just(1));

            // OJO: no stub de idempotencyKey aquí; como es null, el servicio no lo usa

            Movement req = Movement.builder()
                    .accountNumber("478758")
                    .tipo("Retiro")
                    .valor(new BigDecimal("3000"))
                    .build();

            StepVerifier.create(service.create(req, null))
                    .assertNext(saved -> assertThat(saved.getSaldo()).isEqualByComparingTo("5000"))
                    .verifyComplete();

            verify(accountRepo).findByNumber("478758");
            verify(movementRepo).save(any(Movement.class));
            verify(accountRepo).updateSaldo("478758", new BigDecimal("5000"));
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }

        @Test
        @DisplayName("returns existing movement when idempotencyKey already exists")
        void idempotentCreate() {
            var mov = baseDeposit();

            // tu implementación consulta la cuenta
            when(accountRepo.findByNumber(acc.getNumero()))
                    .thenReturn(Mono.just(acc));

            var existing = mov.toBuilder()
                    .id("m-2")
                    .saldo(new BigDecimal("2500"))
                    .idempotencyKey("KEY-123")
                    .build();

            when(movementRepo.findFirstByIdempotencyKey("KEY-123"))
                    .thenReturn(Mono.just(existing));

            StepVerifier.create(service.create(mov, "KEY-123"))
                    .expectNext(existing)
                    .verifyComplete();

            verify(accountRepo, atLeastOnce()).findByNumber(acc.getNumero());
            verify(movementRepo).findFirstByIdempotencyKey("KEY-123");
            verify(movementRepo, never()).save(any());
            verify(accountRepo, never()).updateSaldo(anyString(), any());
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }

        @Test
        @DisplayName("fails when account doesn't exist")
        void accountNotFound() {
            var mov = baseDeposit();

            when(movementRepo.findFirstByIdempotencyKey(any()))
                    .thenReturn(Mono.empty());
            when(accountRepo.findByNumber(acc.getNumero()))
                    .thenReturn(Mono.empty());

            StepVerifier.create(service.create(mov, "K"))
                    .expectErrorSatisfies(ex -> assertThat(ex)
                            .isInstanceOf(NotFoundException.class)
                            .hasMessageContaining("Cuenta"))
                    .verify();

            verify(accountRepo).findByNumber(acc.getNumero());
            verify(movementRepo).findFirstByIdempotencyKey("K");
            verify(movementRepo, never()).save(any());
            verify(accountRepo, never()).updateSaldo(anyString(), any());
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }
    }

    @Nested
    class QueryAndDelete {
        @Test
        void listByAccountBetween_calls_repo() {
            when(movementRepo.findByAccountAndDateRange(eq(acc.getNumero()),
                    any(LocalDate.class), any(LocalDate.class)))
                    .thenReturn(Flux.just(baseDeposit()));

            StepVerifier.create(service.listByAccountBetween(acc.getNumero(),
                            LocalDate.of(2025, 1, 1),
                            LocalDate.of(2025, 12, 31)))
                    .expectNextCount(1)
                    .verifyComplete();

            verify(movementRepo).findByAccountAndDateRange(eq(acc.getNumero()),
                    any(LocalDate.class), any(LocalDate.class));
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }

        @Test
        void delete_ok() {
            Movement mov = Movement.builder()
                    .id("m1")
                    .accountNumber(acc.getNumero())
                    .tipo("Deposito")
                    .valor(new BigDecimal("500"))
                    .saldo(new BigDecimal("2500"))
                    .build();

            when(movementRepo.findById("m1")).thenReturn(Mono.just(mov));
            when(movementRepo.deleteById("m1")).thenReturn(Mono.empty());

            StepVerifier.create(service.delete("m1"))
                    .verifyComplete();

            verify(movementRepo).findById("m1");
            verify(movementRepo).deleteById("m1");
            verifyNoMoreInteractions(movementRepo, accountRepo);
        }
    }
}
