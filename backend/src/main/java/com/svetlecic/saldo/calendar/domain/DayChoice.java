package com.svetlecic.saldo.calendar.domain;

import static java.util.Objects.requireNonNullElse;

import com.svetlecic.saldo.common.domain.Person;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record DayChoice(
    DayStatus status,
    @Nullable Person driver,
    @Nullable Direction direction,
    @Nullable BigDecimal km,
    @Nullable Person tollPayer,
    @Nullable BigDecimal fuelAmount,
    @Nullable BigDecimal tollAmount,
    @Nullable String note) {

    public static DayChoice skipped(@Nullable String note) {
        return new DayChoice(DayStatus.SKIPPED, null, null, null, null, null, null, note);
    }

    public boolean isDriven() {
        return DayStatus.DRIVEN.equals(status);
    }

    public @Nullable Trip toTrip() {
        if (!isDriven()) {
            return null;
        }
        var tripDriver = requireNonNullElse(driver, Person.COLLEAGUE);
        return new Trip(tripDriver, requireNonNullElse(direction, Direction.BOTH), km,
            requireNonNullElse(tollPayer, tripDriver), fuelAmount, tollAmount);
    }
}
