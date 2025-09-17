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
        @DisplayName("crea cliente y retorna la entidad guardada (misma instancia)")
        void create_ok() {
            // given
            Customer input = mock(Customer.class);
            Person person = mock(Person.class);
            when(input.getPerson()).thenReturn(person);
            when(person.getIdentificacion()).thenReturn("DOC-123");

            when(repository.existsByIdentificacion("DOC-123")).thenReturn(Mono.just(false));

            lenient().when(person.getNombre()).thenReturn("Juan");
            lenient().when(person.getGenero()).thenReturn("M");
            lenient().when(person.getEdad()).thenReturn(30);
            lenient().when(person.getDireccion()).thenReturn("Calle 1");
            lenient().when(person.getTelefono()).thenReturn("0999999999");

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
        @DisplayName("retorna cliente cuando existe")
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
        @DisplayName("lanza NotFoundException cuando no existe")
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
        @DisplayName("actualiza y retorna entidad guardada (misma instancia devuelta por el repo)")
        void update_ok() {
            Customer existing = mock(Customer.class);
            Person existingPerson = mock(Person.class);
            when(existing.getPerson()).thenReturn(existingPerson);

            Customer request = mock(Customer.class);
            Person requestPerson = mock(Person.class);
            when(request.getPerson()).thenReturn(requestPerson);

            when(requestPerson.getNombre()).thenReturn("Nombre Nuevo");

            lenient().when(requestPerson.getGenero()).thenReturn("F");
            lenient().when(requestPerson.getEdad()).thenReturn(26);
            lenient().when(requestPerson.getIdentificacion()).thenReturn("DOC-321");
            lenient().when(requestPerson.getDireccion()).thenReturn("Calle 2");
            lenient().when(requestPerson.getTelefono()).thenReturn("0900000001");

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
        @DisplayName("lanza NotFoundException si el id no existe")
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
        @DisplayName("elimina cuando existe")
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
        @DisplayName("lanza NotFoundException cuando no existe")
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
