package com.svetlecic.saldo.settlement.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;

public class CutoffOutOfRangeException extends ApplicationException {

    public CutoffOutOfRangeException(LocalDate cutoff, LocalDate openFrom, LocalDate today) {
        super(HttpStatus.CONFLICT, "CUTOFF_OUT_OF_RANGE",
            "Settlement must end between %s and %s, not on %s".formatted(openFrom, today, cutoff));
    }
}
