package com.svetlecic.saldo.settlement.validator;

import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.ErrorCatchStrategy;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.NoteMaxLengthRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import com.svetlecic.saldo.settlement.dto.SettlementRequest;
import org.springframework.stereotype.Component;

@Component
public class SettlementValidator implements RuleValidator<SettlementRequest> {

    @Override
    public void validate(SettlementRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DecimalRangeRule("amountPaid", request.amountPaid(), "0.01", "10000", RuleCode.AMOUNT_OUT_OF_RANGE))
            .rule(new NoteMaxLengthRule("note", request.note()))
            .strategy(ErrorCatchStrategy.ALL_CATCH)
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
