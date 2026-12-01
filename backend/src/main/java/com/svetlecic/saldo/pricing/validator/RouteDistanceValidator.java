package com.svetlecic.saldo.pricing.validator;

import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import com.svetlecic.saldo.pricing.dto.RouteDistanceRequest;
import org.springframework.stereotype.Component;

@Component
public class RouteDistanceValidator implements RuleValidator<RouteDistanceRequest> {

    @Override
    public void validate(RouteDistanceRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DecimalRangeRule("roundTripKm", request.roundTripKm(), "1", "500", RuleCode.KM_OUT_OF_RANGE))
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
