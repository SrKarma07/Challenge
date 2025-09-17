package com.customer.domain.exception;

public final class NotFoundException extends DomainException {
    public NotFoundException(String what, String by) { super(what + " no encontrado: " + by); }
}
