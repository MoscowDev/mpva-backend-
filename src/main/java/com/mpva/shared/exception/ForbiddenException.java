package com.mpva.shared.exception;

public class ForbiddenException extends MpvaException {

    public ForbiddenException(String message) {
        super(message, "FORBIDDEN");
    }
}
