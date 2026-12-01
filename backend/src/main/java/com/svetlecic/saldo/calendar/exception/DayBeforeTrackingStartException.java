package com.svetlecic.saldo.calendar.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;

public class DayBeforeTrackingStartException extends ApplicationException {

    public DayBeforeTrackingStartException(LocalDate day, LocalDate trackingStart) {
        super(HttpStatus.CONFLICT, "DAY_BEFORE_TRACKING_START",
            "Day %s is before tracking starts on %s".formatted(day, trackingStart));
    }
}
