package com.svetlecic.saldo.settlement.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;

public class NothingToSettleException extends ApplicationException {

    public NothingToSettleException(LocalDate cutoff) {
        super(HttpStatus.CONFLICT, "NOTHING_TO_SETTLE", "There is nothing to settle up to %s".formatted(cutoff));
    }
}
