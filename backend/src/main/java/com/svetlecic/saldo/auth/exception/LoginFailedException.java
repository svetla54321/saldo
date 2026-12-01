package com.svetlecic.saldo.auth.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class LoginFailedException extends ApplicationException {

    public LoginFailedException() {
        super(HttpStatus.UNAUTHORIZED, "LOGIN_FAILED", "Wrong username or password");
    }
}
