package com.svetlecic.saldo.calendar.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class AbsenceNotFoundException extends ApplicationException {

    public AbsenceNotFoundException(long id) {
        super(HttpStatus.NOT_FOUND, "ABSENCE_NOT_FOUND", "Absence %d not found".formatted(id));
    }
}
