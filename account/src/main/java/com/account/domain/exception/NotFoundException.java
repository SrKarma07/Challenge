package com.account.domain.exception;

public class NotFoundException extends DomainException {
    public NotFoundException(String recurso, String criterio) {
        super(recurso + " no encontrado (" + criterio + ")");
    }
}
