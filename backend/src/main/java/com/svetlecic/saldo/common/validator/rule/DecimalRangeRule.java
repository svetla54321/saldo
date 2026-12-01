package com.svetlecic.saldo.common.validator.rule;

import static java.util.Objects.isNull;

import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public class DecimalRangeRule extends AbstractRule {

    private final @Nullable BigDecimal value;
    private final BigDecimal min;
    private final BigDecimal max;
    private final RuleCode ruleCode;

    public DecimalRangeRule(String field, @Nullable BigDecimal value, String min, String max, RuleCode ruleCode) {
        super(field);
        this.value = value;
        this.min = new BigDecimal(min);
        this.max = new BigDecimal(max);
        this.ruleCode = ruleCode;
    }

    @Override
    public RuleCode getRuleCode() {
        return ruleCode;
    }

    @Override
    public String getMessage() {
        return "must be between %s and %s".formatted(min.toPlainString(), max.toPlainString());
    }

    @Override
    protected boolean isValid() {
        return isNull(value) || (value.compareTo(min) >= 0 && value.compareTo(max) <= 0);
    }
}
