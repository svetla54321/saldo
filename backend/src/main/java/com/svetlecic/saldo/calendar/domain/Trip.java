package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.common.domain.Person;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record Trip(
    Person driver,
    Direction direction,
    @Nullable BigDecimal km,
    Person tollPayer,
    @Nullable BigDecimal fuelAmount,
    @Nullable BigDecimal tollAmount) {

    public static Trip scheduled(Person driver) {
        return new Trip(driver, Direction.BOTH, null, driver, null, null);
    }

    public int passes() {
        return Direction.BOTH.equals(direction) ? 2 : 1;
    }
}
