package com.svetlecic.saldo.common.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Person {
    ME("ME", "Ja"),
    COLLEAGUE("COLLEAGUE", "Kolega");

    private final String code;
    private final String description;

    public static Person fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(Person.class, "code", code));
    }
}
