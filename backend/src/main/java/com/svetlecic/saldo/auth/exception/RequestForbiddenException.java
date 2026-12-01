package com.svetlecic.saldo.auth.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class RequestForbiddenException extends ApplicationException {

    public RequestForbiddenException() {
        super(HttpStatus.FORBIDDEN, "REQUEST_FORBIDDEN", "Request rejected; reload the page and try again");
    }
}
