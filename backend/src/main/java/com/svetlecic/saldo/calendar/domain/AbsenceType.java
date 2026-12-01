package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.common.exception.EnumValueNotFoundException;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AbsenceType {
    VACATION("VACATION", "Godišnji"),
    SICK_LEAVE("SICK_LEAVE", "Bolovanje"),
    REMOTE("REMOTE", "Rad od kuće"),
    OTHER("OTHER", "Ostalo");

    private final String code;
    private final String description;

    public static AbsenceType fromCode(String code) {
        return Arrays.stream(values())
            .filter(value -> value.code.equals(code.trim()))
            .findAny()
            .orElseThrow(() -> new EnumValueNotFoundException(AbsenceType.class, "code", code));
    }
}
