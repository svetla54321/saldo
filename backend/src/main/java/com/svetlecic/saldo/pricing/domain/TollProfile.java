package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TollProfile {
    STANDARD("STANDARD", "Standardni ENC"),
    PREPAID("PREPAID", "Prepaid ENC");

    private final String code;
    private final String description;

    public static TollProfile fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(TollProfile.class, "code", code));
    }
}
