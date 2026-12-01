package com.svetlecic.saldo.calendar.validator;

import com.svetlecic.saldo.calendar.dto.AbsenceRequest;
import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.ErrorCatchStrategy;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DateOrderRule;
import com.svetlecic.saldo.common.validator.rule.DateRangeLengthRule;
import com.svetlecic.saldo.common.validator.rule.NoteMaxLengthRule;
import org.springframework.stereotype.Component;

@Component
public class AbsenceValidator implements RuleValidator<AbsenceRequest> {

    @Override
    public void validate(AbsenceRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DateOrderRule("endDate", request.startDate(), request.endDate()))
            .rule(new DateRangeLengthRule("endDate", request.startDate(), request.endDate(), 366))
            .rule(new NoteMaxLengthRule("note", request.note()))
            .strategy(ErrorCatchStrategy.ALL_CATCH)
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
