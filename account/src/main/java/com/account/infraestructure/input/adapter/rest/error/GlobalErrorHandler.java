package com.account.infraestructure.input.adapter.rest.error;

import com.account.domain.exception.BusinessRuleException;
import com.account.domain.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
public class GlobalErrorHandler {

    @ExceptionHandler(NotFoundException.class)
    public Mono<ProblemDetail> handleNotFound(NotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        pd.setTitle("Recurso no encontrado");
        pd.setDetail(ex.getMessage());
        return Mono.just(pd);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public Mono<ProblemDetail> handleBusiness(BusinessRuleException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        pd.setTitle("Regla de negocio");
        pd.setDetail(ex.getMessage());
        return Mono.just(pd);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Mono<ProblemDetail> handleIntegrity(DataIntegrityViolationException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        pd.setTitle("Conflicto de datos");
        pd.setDetail("Violación de integridad de datos: " + ex.getMostSpecificCause().getMessage());
        return Mono.just(pd);
    }

    @ExceptionHandler({ResponseStatusException.class, ErrorResponseException.class})
    public Mono<ProblemDetail> handleSpringStatus(Exception ex) {
        HttpStatusCode code =
                (ex instanceof ResponseStatusException rse) ? rse.getStatusCode()
                        : (ex instanceof ErrorResponseException ere) ? ere.getStatusCode()
                        : HttpStatus.INTERNAL_SERVER_ERROR;
        ProblemDetail pd = ProblemDetail.forStatus(code);
        pd.setTitle("Error HTTP");
        pd.setDetail(ex.getMessage());
        return Mono.just(pd);
    }

    @ExceptionHandler(Exception.class)
    public Mono<ProblemDetail> handleGeneric(Exception ex) {
        log.error("[error] inesperado", ex);
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Error inesperado");
        pd.setDetail(ex.getMessage());
        return Mono.just(pd);
    }
}
