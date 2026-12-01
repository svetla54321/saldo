package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FuelPriceSource {
    MANUAL("MANUAL", "Ručni unos"),
    MINISTRY("MINISTRY", "Ministarstvo gospodarstva");

    private final String code;
    private final String description;

    public static FuelPriceSource fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(FuelPriceSource.class, "code", code));
    }
}
