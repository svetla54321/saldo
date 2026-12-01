package com.svetlecic.saldo.calendar.domain;

import static java.util.Objects.nonNull;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.cost.domain.TripCost;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record PlannedDay(
    LocalDate day,
    DayKind kind,
    boolean scheduled,
    @Nullable String holidayName,
    @Nullable AbsenceType absenceType,
    @Nullable Person absentPerson,
    @Nullable Trip trip,
    @Nullable DayChoice entry,
    boolean locked,
    boolean future,
    @Nullable TripCost cost) {

    public boolean hasCost() {
        return nonNull(cost);
    }

    public boolean isConflict() {
        return nonNull(entry) && nonNull(trip) && (nonNull(holidayName) || nonNull(absenceType));
    }
}
