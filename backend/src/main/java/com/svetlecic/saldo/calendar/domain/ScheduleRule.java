package com.svetlecic.saldo.calendar.domain;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.calendar.domain.converter.WeekdaysConverter;
import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.common.domain.converter.PersonConverter;
import com.svetlecic.saldo.common.persistence.BaseEntity;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScheduleRule extends BaseEntity {

    private LocalDate validFrom;

    private @Nullable LocalDate validTo;

    @Convert(converter = WeekdaysConverter.class)
    private Set<DayOfWeek> weekdays;

    @Convert(converter = PersonConverter.class)
    private Person driver;

    public ScheduleRule(LocalDate validFrom, Set<DayOfWeek> weekdays, Person driver) {
        this.validFrom = validFrom;
        this.weekdays = EnumSet.copyOf(weekdays);
        this.driver = driver;
    }

    public boolean appliesTo(LocalDate day) {
        return !day.isBefore(validFrom) && (isNull(validTo) || !day.isAfter(validTo))
            && weekdays.contains(day.getDayOfWeek());
    }

    public void change(Set<DayOfWeek> newWeekdays, Person newDriver) {
        this.weekdays = EnumSet.copyOf(newWeekdays);
        this.driver = newDriver;
    }

    public void endOn(LocalDate lastDay) {
        this.validTo = lastDay;
    }
}
