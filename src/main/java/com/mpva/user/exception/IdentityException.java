package com.mpva.user.exception;

import com.mpva.shared.exception.MpvaException;

public class IdentityException extends MpvaException {

    public IdentityException(String message, String errorCode) {
        super(message, errorCode);
    }
}
