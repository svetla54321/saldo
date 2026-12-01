package com.svetlecic.saldo.calendar.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;

public class ScheduleRuleConflictException extends ApplicationException {

    public ScheduleRuleConflictException(LocalDate validFrom, LocalDate currentFrom) {
        super(HttpStatus.CONFLICT, "SCHEDULE_RULE_CONFLICT",
            "A new schedule must start after the current one, which starts on %s, not on %s"
                .formatted(currentFrom, validFrom));
    }
}
