package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Direction {
    BOTH("BOTH", "Povratno"),
    TO_WORK("TO_WORK", "Samo u Zagreb"),
    FROM_WORK("FROM_WORK", "Samo iz Zagreba");

    private final String code;
    private final String description;

    public static Direction fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(Direction.class, "code", code));
    }
}
