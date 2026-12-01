package com.svetlecic.saldo.common.validator.rule;

import static java.util.Objects.isNull;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public class DateOrderRule extends AbstractRule {

    private final @Nullable LocalDate start;
    private final @Nullable LocalDate end;

    public DateOrderRule(String field, @Nullable LocalDate start, @Nullable LocalDate end) {
        super(field);
        this.start = start;
        this.end = end;
    }

    @Override
    public RuleCode getRuleCode() {
        return RuleCode.DATE_RANGE_REVERSED;
    }

    @Override
    public String getMessage() {
        return "must not be before the start date";
    }

    @Override
    protected boolean isValid() {
        return isNull(start) || isNull(end) || !end.isBefore(start);
    }
}
