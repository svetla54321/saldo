package com.svetlecic.saldo.pricing.validator;

import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import com.svetlecic.saldo.pricing.dto.ConsumptionRequest;
import org.springframework.stereotype.Component;

@Component
public class ConsumptionValidator implements RuleValidator<ConsumptionRequest> {

    @Override
    public void validate(ConsumptionRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DecimalRangeRule("litersPer100km", request.litersPer100km(), "1", "30",
                RuleCode.CONSUMPTION_OUT_OF_RANGE))
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
