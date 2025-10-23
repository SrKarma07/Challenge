package com.account.application.service;

import com.account.application.output.port.AccountRepositoryPort;
import com.account.domain.exception.DuplicateAccountNumberException;
import com.account.domain.exception.NotFoundException;
import com.account.domain.model.Account;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    AccountRepositoryPort repo;

    @InjectMocks
    AccountService service;

    private Account newAccount() {
        return Account.builder()
                .number("478758")
                .type("Ahorro")
                .balance(new BigDecimal("2000"))
                .state(true)
                .customerId("6b4beb4f-36ea-4829-8220-fa101e91a72c")
                .build();
    }

    @Nested
    class Create {
        @Test
        @DisplayName("creates an account when number does not exist")
        void createsAccount() {
            var acc = newAccount();

            when(repo.existsByNumber(acc.getNumber())).thenReturn(Mono.just(false));
            when(repo.save(any(Account.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

            StepVerifier.create(service.create(acc))
                    .assertNext(saved -> {
                        assertThat(saved.getNumber()).isEqualTo(acc.getNumber());
                        assertThat(saved.getType()).isEqualTo("Ahorro");
                        assertThat(saved.getBalance()).isEqualByComparingTo("2000");
                        assertThat(saved.getState()).isTrue();
                        assertThat(saved.getCustomerId()).isEqualTo(acc.getCustomerId());
                    })
                    .verifyComplete();

            verify(repo).existsByNumber("478758");
            verify(repo).save(any(Account.class));
        }

        @Test
        @DisplayName("fails with DuplicateAccountNumberException when number already exists")
        void duplicateNumber() {
            var acc = newAccount();
            when(repo.existsByNumber(acc.getNumber())).thenReturn(Mono.just(true));

            StepVerifier.create(service.create(acc))
                    .expectErrorSatisfies(ex -> assertThat(ex)
                            .isInstanceOf(DuplicateAccountNumberException.class)
                            .hasMessageContaining("already exists"))
                    .verify();

            verify(repo, never()).save(any());
        }
    }

    @Nested
    class GetAndList {
        @Test
        void getByNumber_found() {
            var acc = newAccount();
            when(repo.findByNumber("478758")).thenReturn(Mono.just(acc));

            StepVerifier.create(service.getByNumber("478758"))
                    .expectNext(acc)
                    .verifyComplete();
        }

        @Test
        void getByNumber_notFound() {
            when(repo.findByNumber("X")).thenReturn(Mono.empty());

            StepVerifier.create(service.getByNumber("X"))
                    .expectErrorSatisfies(ex -> assertThat(ex)
                            .isInstanceOf(NotFoundException.class)
                            .hasMessageContaining("number=X"))
                    .verify();
        }

        @Test
        void list_all_when_customerId_blank() {
            var a1 = newAccount();
            var a2 = newAccount().toBuilder().number("999").build();

            when(repo.findAll()).thenReturn(Flux.just(a1, a2));

            StepVerifier.create(service.list(null))
                    .expectNext(a1, a2)
                    .verifyComplete();

            StepVerifier.create(service.list(""))
                    .expectNext(a1, a2)
                    .verifyComplete();
        }

        @Test
        void list_by_customer_when_customerId_provided() {
            var a1 = newAccount();
            when(repo.findByCustomerId(a1.getCustomerId())).thenReturn(Flux.just(a1));

            StepVerifier.create(service.list(a1.getCustomerId()))
                    .expectNext(a1)
                    .verifyComplete();
        }
    }

    @Nested
    class UpdateAndDelete {
        @Test
        void update_merges_patch_and_saves() {
            var existing = newAccount();
            when(repo.findByNumber(existing.getNumber())).thenReturn(Mono.just(existing));
            when(repo.save(any(Account.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

            var patch = Account.builder()
                    .type("Corriente")
                    .state(false)
                    .balance(new BigDecimal("1500")) // should be applied if service allows balance patch
                    .build();

            StepVerifier.create(service.update(existing.getNumber(), patch))
                    .assertNext(updated -> {
                        assertThat(updated.getNumber()).isEqualTo(existing.getNumber());
                        assertThat(updated.getType()).isEqualTo("Corriente");
                        assertThat(updated.getState()).isFalse();
                        assertThat(updated.getBalance()).isEqualByComparingTo("1500");
                    })
                    .verifyComplete();

            ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
            verify(repo).save(captor.capture());
            assertThat(captor.getValue().getNumber()).isEqualTo(existing.getNumber());
        }

        @Test
        void delete_by_number_ok() {
            when(repo.findByNumber("478758")).thenReturn(Mono.just(newAccount()));
            when(repo.deleteByNumber("478758")).thenReturn(Mono.empty());

            StepVerifier.create(service.delete("478758"))
                    .verifyComplete();

            verify(repo).deleteByNumber("478758");
        }
    }
}