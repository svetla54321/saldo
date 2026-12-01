package com.svetlecic.saldo.settings.validator;

import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.ErrorCatchStrategy;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import com.svetlecic.saldo.settings.dto.SettingsRequest;
import org.springframework.stereotype.Component;

@Component
public class SettingsValidator implements RuleValidator<SettingsRequest> {

    @Override
    public void validate(SettingsRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DecimalRangeRule("myShare", request.myShare(), "0", "1", RuleCode.MY_SHARE_OUT_OF_RANGE))
            .rule(new DecimalRangeRule("openingBalance", request.openingBalance(), "-10000", "10000",
                RuleCode.OPENING_BALANCE_OUT_OF_RANGE))
            .strategy(ErrorCatchStrategy.ALL_CATCH)
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
