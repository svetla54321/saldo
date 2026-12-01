package com.svetlecic.saldo.auth.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class NotSignedInException extends ApplicationException {

    public NotSignedInException() {
        super(HttpStatus.UNAUTHORIZED, "NOT_SIGNED_IN", "Sign in first");
    }
}
