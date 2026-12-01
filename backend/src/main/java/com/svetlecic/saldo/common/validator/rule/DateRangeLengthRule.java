package com.svetlecic.saldo.common.validator.rule;

import static java.util.Objects.isNull;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.jspecify.annotations.Nullable;

public class DateRangeLengthRule extends AbstractRule {

    private final @Nullable LocalDate start;
    private final @Nullable LocalDate end;
    private final int maxDays;

    public DateRangeLengthRule(String field, @Nullable LocalDate start, @Nullable LocalDate end, int maxDays) {
        super(field);
        this.start = start;
        this.end = end;
        this.maxDays = maxDays;
    }

    @Override
    public RuleCode getRuleCode() {
        return RuleCode.DATE_RANGE_TOO_LONG;
    }

    @Override
    public String getMessage() {
        return "must be at most %d days after the start date".formatted(maxDays);
    }

    @Override
    protected boolean isValid() {
        return isNull(start) || isNull(end) || ChronoUnit.DAYS.between(start, end) <= maxDays;
    }
}
