package com.svetlecic.saldo.settlement.domain;

import com.svetlecic.saldo.calendar.domain.PlannedDay;
import com.svetlecic.saldo.common.domain.Person;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OpenPeriod(
    LocalDate from,
    LocalDate to,
    BigDecimal carryIn,
    List<PlannedDay> trips,
    BigDecimal balance) {

    public Person payer() {
        return balance.signum() >= 0 ? Person.ME : Person.COLLEAGUE;
    }

    public boolean isEmpty() {
        return trips.isEmpty() && balance.signum() == 0;
    }

    public long tripCountBy(Person driver) {
        return trips.stream().filter(day -> driver.equals(day.trip().driver())).count();
    }
}
