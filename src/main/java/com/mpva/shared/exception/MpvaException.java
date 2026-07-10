package com.mpva.shared.exception;

public class MpvaException extends RuntimeException {

    private final String errorCode;

    public MpvaException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public MpvaException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
