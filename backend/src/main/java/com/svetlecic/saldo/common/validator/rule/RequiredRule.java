package com.svetlecic.saldo.common.validator.rule;

import static java.util.Objects.nonNull;

import org.jspecify.annotations.Nullable;

public class RequiredRule extends AbstractRule {

    private final @Nullable Object value;
    private final RuleCode ruleCode;

    public RequiredRule(String field, @Nullable Object value, RuleCode ruleCode) {
        super(field);
        this.value = value;
        this.ruleCode = ruleCode;
    }

    @Override
    public RuleCode getRuleCode() {
        return ruleCode;
    }

    @Override
    public String getMessage() {
        return "is required";
    }

    @Override
    protected boolean isValid() {
        return nonNull(value);
    }
}
