package com.svetlecic.saldo.calendar.validator;

import com.svetlecic.saldo.calendar.domain.DateRange;
import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.ErrorCatchStrategy;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DateOrderRule;
import com.svetlecic.saldo.common.validator.rule.DateRangeLengthRule;
import org.springframework.stereotype.Component;

@Component
public class DateRangeValidator implements RuleValidator<DateRange> {

    public static final int MAX_DAYS = 400;

    @Override
    public void validate(DateRange range) {
        var violations = RuleExecutor.builder()
            .rule(new DateOrderRule("to", range.from(), range.to()))
            .rule(new DateRangeLengthRule("to", range.from(), range.to(), MAX_DAYS))
            .strategy(ErrorCatchStrategy.FIRST_CATCH)
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
