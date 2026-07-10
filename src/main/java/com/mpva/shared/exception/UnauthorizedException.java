package com.mpva.shared.exception;

public class UnauthorizedException extends MpvaException {

    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED");
    }
}
