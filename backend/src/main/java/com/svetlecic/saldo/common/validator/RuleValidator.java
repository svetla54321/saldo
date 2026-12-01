package com.svetlecic.saldo.common.validator;

public interface RuleValidator<T> {

    void validate(T value);
}
