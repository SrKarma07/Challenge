package com.customer.application.service;

import com.customer.application.output.port.CustomerRepositoryPort;
import com.customer.domain.exception.NotFoundException;
import com.customer.domain.model.Customer;
import com.customer.domain.model.Person;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    CustomerRepositoryPort repository;

    @InjectMocks
    CustomerService service;

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("creates client and returns the saved entity")
        void create_ok() {
            // given
            Customer input = mock(Customer.class);
            Person person = mock(Person.class);
            when(input.getPerson()).thenReturn(person);
            when(person.getIdentification()).thenReturn("DOC-123");

            when(repository.existsByIdentification("DOC-123")).thenReturn(Mono.just(false));

            lenient().when(person.getName()).thenReturn("Juan");
            lenient().when(person.getGender()).thenReturn("M");
            lenient().when(person.getAge()).thenReturn(30);
            lenient().when(person.getAddress()).thenReturn("Address 1");
            lenient().when(person.getPhoneNumber()).thenReturn("0999999999");

            Customer saved = mock(Customer.class);
            when(repository.save(any(Customer.class))).thenReturn(Mono.just(saved));

            StepVerifier.create(service.create(input))
                    .assertNext(result -> assertThat(result).isSameAs(saved))
                    .verifyComplete();

            verify(repository).save(input);
            verifyNoMoreInteractions(repository);
        }
    }

    @Nested
    @DisplayName("getById")
    class GetById {

        @Test
        @DisplayName("returns client when it exists")
        void found() {
            Customer existing = mock(Customer.class);
            when(repository.findById("ID-1")).thenReturn(Mono.just(existing));

            StepVerifier.create(service.getById("ID-1"))
                    .assertNext(result -> assertThat(result).isSameAs(existing))
                    .verifyComplete();

            verify(repository).findById("ID-1");
            verifyNoMoreInteractions(repository);
        }

        @Test
        @DisplayName("throws NotFoundException when it does not exist")
        void notFound() {
            when(repository.findById("ID-404")).thenReturn(Mono.empty());

            StepVerifier.create(service.getById("ID-404"))
                    .expectErrorSatisfies(ex -> assertThat(ex).isInstanceOf(NotFoundException.class))
                    .verify();

            verify(repository).findById("ID-404");
            verifyNoMoreInteractions(repository);
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("updates and returns saved entity")
        void update_ok() {
            Customer existing = mock(Customer.class);
            Person existingPerson = mock(Person.class);
            when(existing.getPerson()).thenReturn(existingPerson);

            Customer request = mock(Customer.class);
            Person requestPerson = mock(Person.class);
            when(request.getPerson()).thenReturn(requestPerson);

            when(requestPerson.getName()).thenReturn("New name");

            lenient().when(requestPerson.getGender()).thenReturn("F");
            lenient().when(requestPerson.getAge()).thenReturn(26);
            lenient().when(requestPerson.getIdentification()).thenReturn("DOC-321");
            lenient().when(requestPerson.getAddress()).thenReturn("Address 2");
            lenient().when(requestPerson.getPhoneNumber()).thenReturn("0900000001");

            Customer updated = mock(Customer.class);

            when(repository.findById("ID-1")).thenReturn(Mono.just(existing));
            when(repository.save(any(Customer.class))).thenReturn(Mono.just(updated));

            StepVerifier.create(service.update("ID-1", request))
                    .assertNext(result -> assertThat(result).isSameAs(updated))
                    .verifyComplete();

            verify(repository).findById("ID-1");
            verify(repository).save(any(Customer.class));
            verifyNoMoreInteractions(repository);
        }

        @Test
        @DisplayName("throws NotFoundException if the id does not exist")
        void update_notFound() {
            when(repository.findById("ID-404")).thenReturn(Mono.empty());

            StepVerifier.create(service.update("ID-404", mock(Customer.class)))
                    .expectErrorSatisfies(ex -> assertThat(ex).isInstanceOf(NotFoundException.class))
                    .verify();

            verify(repository).findById("ID-404");
            verify(repository, never()).save(any(Customer.class));
            verifyNoMoreInteractions(repository);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("deletes when it exists")
        void delete_ok() {
            Customer existing = mock(Customer.class);
            when(existing.getId()).thenReturn("ID-1");

            when(repository.findById("ID-1")).thenReturn(Mono.just(existing));
            when(repository.deleteById("ID-1")).thenReturn(Mono.empty());

            StepVerifier.create(service.delete("ID-1"))
                    .verifyComplete();

            verify(repository).findById("ID-1");
            verify(repository).deleteById("ID-1");
            verifyNoMoreInteractions(repository);
        }

        @Test
        @DisplayName("throws NotFoundException when it does not exist")
        void delete_notFound() {
            when(repository.findById("nope")).thenReturn(Mono.empty());

            StepVerifier.create(service.delete("nope"))
                    .expectErrorSatisfies(ex -> assertThat(ex).isInstanceOf(NotFoundException.class))
                    .verify();

            verify(repository).findById("nope");
            verify(repository, never()).deleteById(any());
            verifyNoMoreInteractions(repository);
        }
    }
}
