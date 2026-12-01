package com.svetlecic.saldo.calendar.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DayKind {
    COLLEAGUE_DRIVES("COLLEAGUE_DRIVES", "Vozi kolega"),
    I_DRIVE("I_DRIVE", "Vozim ja"),
    SKIPPED("SKIPPED", "Nismo išli"),
    ABSENCE("ABSENCE", "Odsutnost"),
    HOLIDAY("HOLIDAY", "Blagdan"),
    NO_TRIP("NO_TRIP", "Bez vožnje"),
    BEFORE_START("BEFORE_START", "Prije početka praćenja");

    private final String code;
    private final String description;
}
