package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FuelPriceStatus {
    ACTIVE("ACTIVE", "Važeća"),
    PROPOSED("PROPOSED", "Prijedlog"),
    REJECTED("REJECTED", "Odbijena");

    private final String code;
    private final String description;

    public static FuelPriceStatus fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(FuelPriceStatus.class, "code", code));
    }
}
