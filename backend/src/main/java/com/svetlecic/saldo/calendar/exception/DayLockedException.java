package com.svetlecic.saldo.calendar.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;

public class DayLockedException extends ApplicationException {

    public DayLockedException(LocalDate day) {
        super(HttpStatus.CONFLICT, "DAY_LOCKED", "Day %s is locked by a settlement".formatted(day));
    }
}
