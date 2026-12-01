package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DayStatus {
    DRIVEN("DRIVEN", "Vozili"),
    SKIPPED("SKIPPED", "Nismo išli");

    private final String code;
    private final String description;

    public static DayStatus fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(DayStatus.class, "code", code));
    }
}
