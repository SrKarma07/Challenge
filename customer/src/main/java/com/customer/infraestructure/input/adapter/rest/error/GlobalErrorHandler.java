package com.customer.infraestructure.input.adapter.rest.error;

import com.customer.domain.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.codec.DecodingException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebInputException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalErrorHandler {

    private static ProblemDetail buildProblem(HttpStatus status, DomainException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(status.getReasonPhrase());
        pd.setDetail(ex.getMessage());
        pd.setType(URI.create("urn:error:customer:" + ex.getErrorCode().name()));
        pd.setProperty("errorCode", ex.getErrorCode().name());
        if (ex.getAttributes() != null && !ex.getAttributes().isEmpty()) {
            pd.setProperty("attributes", ex.getAttributes());
        }
        return pd;
    }

    private static ProblemDetail buildProblem(HttpStatus status, String title, String detail, DomainErrorCode code, Map<String,Object> attrs) {
        ProblemDetail pd = ProblemDetail.forStatus(status);
        pd.setTitle(title);
        pd.setDetail(detail);
        pd.setType(URI.create("urn:error:customer:" + code.name()));
        pd.setProperty("errorCode", code.name());
        if (attrs != null && !attrs.isEmpty()) pd.setProperty("attributes", attrs);
        return pd;
    }

    @ExceptionHandler(NotFoundException.class)
    public Mono<ProblemDetail> handleNotFound(NotFoundException ex) {
        return Mono.just(buildProblem(HttpStatus.NOT_FOUND, ex));
    }

    @ExceptionHandler(DuplicateIdentificationException.class)
    public Mono<ProblemDetail> handleDuplicate(DuplicateIdentificationException ex) {
        return Mono.just(buildProblem(HttpStatus.CONFLICT, ex));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public Mono<ProblemDetail> handleBadRequest(InvalidRequestException ex) {
        return Mono.just(buildProblem(HttpStatus.BAD_REQUEST, ex));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Mono<ProblemDetail> handleIntegrity(DataIntegrityViolationException ex) {
        String mostSpecific = (ex.getMostSpecificCause() != null) ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        return Mono.just(
                buildProblem(
                        HttpStatus.CONFLICT,
                        "Data conflict",
                        "Data integrity violation: " + mostSpecific,
                        DomainErrorCode.DATA_CONFLICT,
                        Map.of("cause", mostSpecific)
                )
        );
    }

    @ExceptionHandler({ResponseStatusException.class, ErrorResponseException.class})
    public Mono<ProblemDetail> handleSpringStatus(Exception ex) {
        HttpStatusCode code =
                (ex instanceof ResponseStatusException rse) ? rse.getStatusCode()
                        : (ex instanceof ErrorResponseException ere) ? ere.getStatusCode()
                        : HttpStatus.INTERNAL_SERVER_ERROR;
        ProblemDetail pd = ProblemDetail.forStatus(code);
        pd.setTitle("HTTP Error");
        pd.setDetail(ex.getMessage());
        pd.setType(URI.create("urn:error:customer:" + DomainErrorCode.UNEXPECTED_ERROR.name()));
        pd.setProperty("errorCode", DomainErrorCode.UNEXPECTED_ERROR.name());
        return Mono.just(pd);
    }

    @ExceptionHandler(DomainException.class)
    public Mono<ProblemDetail> handleOtherDomain(DomainException ex) {
        return Mono.just(buildProblem(HttpStatus.UNPROCESSABLE_ENTITY, ex));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ProblemDetail> handleGeneric(Exception ex) {
        log.error("[error] unexpected", ex);
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Unexpected Error");
        pd.setDetail(ex.getMessage());
        pd.setType(URI.create("urn:error:customer:" + DomainErrorCode.UNEXPECTED_ERROR.name()));
        pd.setProperty("errorCode", DomainErrorCode.UNEXPECTED_ERROR.name());
        return Mono.just(pd);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ProblemDetail> handleBind(WebExchangeBindException ex) {
        List<Map<String, Object>> errors = ex.getFieldErrors().stream()
                .map(fe -> Map.<String, Object>of(
                        "field", fe.getField(),
                        "message", fe.getDefaultMessage(),
                        "rejectedValue", fe.getRejectedValue()
                ))
                .toList();

        ProblemDetail pd = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Validation error",
                "Invalid request payload or parameters",
                DomainErrorCode.INVALID_REQUEST,
                Map.of("errors", errors)
        );
        pd.setProperty("contentType", MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        return Mono.just(pd);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Mono<ProblemDetail> handleConstraint(ConstraintViolationException ex) {
        List<Map<String, Object>> violations = ex.getConstraintViolations().stream()
                .map(v -> Map.<String, Object>of(
                        "field", v.getPropertyPath().toString(),
                        "message", v.getMessage(),
                        "rejectedValue", v.getInvalidValue()
                ))
                .toList();

        ProblemDetail pd = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Constraint violation",
                "Invalid request parameters",
                DomainErrorCode.INVALID_REQUEST,
                Map.of("errors", violations)
        );
        return Mono.just(pd);
    }

    @ExceptionHandler({ ServerWebInputException.class, DecodingException.class, DateTimeParseException.class })
    public Mono<ProblemDetail> handleInputErrors(Exception ex) {
        String detail;
        if (ex instanceof ServerWebInputException swe) {
            detail = (swe.getReason() != null) ? swe.getReason() : "Invalid request input";
        } else if (ex instanceof DecodingException) {
            detail = "Malformed or unreadable request body";
        } else if (ex instanceof DateTimeParseException) {
            detail = "Invalid date format (expected ISO-8601)";
        } else {
            detail = "Invalid request input";
        }

        ProblemDetail pd = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                detail,
                DomainErrorCode.INVALID_REQUEST,
                null
        );
        return Mono.just(pd);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Mono<ProblemDetail> handleDuplicateKey(DuplicateKeyException ex) {
        String cause = (ex.getMostSpecificCause() != null) ? ex.getMostSpecificCause().getMessage() : ex.getMessage();
        ProblemDetail pd = buildProblem(
                HttpStatus.CONFLICT,
                "Data conflict",
                "Duplicate key detected: " + cause,
                DomainErrorCode.DATA_CONFLICT,
                Map.of("cause", cause)
        );
        return Mono.just(pd);
    }
}
