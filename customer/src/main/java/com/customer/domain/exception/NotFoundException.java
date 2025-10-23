package com.customer.domain.exception;

public final class NotFoundException extends DomainException {
    public NotFoundException(String what, String by) { super(what + " not found: " + by); }
}
