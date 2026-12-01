package com.svetlecic.saldo.pricing.validator;

import com.svetlecic.saldo.common.exception.BusinessRuleValidationException;
import com.svetlecic.saldo.common.validator.RuleExecutor;
import com.svetlecic.saldo.common.validator.RuleValidator;
import com.svetlecic.saldo.common.validator.rule.DecimalRangeRule;
import com.svetlecic.saldo.common.validator.rule.RuleCode;
import com.svetlecic.saldo.pricing.dto.FuelPriceRequest;
import org.springframework.stereotype.Component;

@Component
public class FuelPriceValidator implements RuleValidator<FuelPriceRequest> {

    public static final String MIN_PRICE = "0.80";
    public static final String MAX_PRICE = "4.00";

    @Override
    public void validate(FuelPriceRequest request) {
        var violations = RuleExecutor.builder()
            .rule(new DecimalRangeRule("price", request.price(), MIN_PRICE, MAX_PRICE, RuleCode.FUEL_PRICE_OUT_OF_RANGE))
            .build()
            .validate();

        if (!violations.isEmpty()) {
            throw new BusinessRuleValidationException(violations);
        }
    }
}
