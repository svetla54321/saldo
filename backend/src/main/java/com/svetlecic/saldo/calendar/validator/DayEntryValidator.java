package com.svetlecic.saldo.calendar.validator;

import com.svetlecic.saldo.calendar.domain.DayStatus;
import com.svetlecic.saldo.calendar.dto.DayEntryRequest;
import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.ErrorCatchStrategy;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.NoteMaxLengthRule;
import com.svetlecic.saldo.common.validator.rule.RequiredRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import org.springframework.stereotype.Component;

@Component
public class DayEntryValidator implements RuleValidator<DayEntryRequest> {

    @Override
    public void validate(DayEntryRequest request) {
        var executor = RuleExecutor.builder()
            .rule(new DecimalRangeRule("km", request.km(), "0.1", "500", RuleCode.KM_OUT_OF_RANGE))
            .rule(new DecimalRangeRule("fuelAmount", request.fuelAmount(), "0", "500", RuleCode.AMOUNT_OUT_OF_RANGE))
            .rule(new DecimalRangeRule("tollAmount", request.tollAmount(), "0", "100", RuleCode.AMOUNT_OUT_OF_RANGE))
            .rule(new NoteMaxLengthRule("note", request.note()))
            .strategy(ErrorCatchStrategy.ALL_CATCH);
        if (DayStatus.DRIVEN.equals(request.status())) {
            executor.rule(new RequiredRule("driver", request.driver(), RuleCode.DRIVER_REQUIRED))
                .rule(new RequiredRule("direction", request.direction(), RuleCode.DIRECTION_REQUIRED));
        }
        var violations = executor.build().validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
