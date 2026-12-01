package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FuelType {
    DIESEL("DIESEL", "Eurodizel"),
    PETROL("PETROL", "Eurosuper 95");

    private final String code;
    private final String description;

    public static FuelType fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(FuelType.class, "code", code));
    }
}
