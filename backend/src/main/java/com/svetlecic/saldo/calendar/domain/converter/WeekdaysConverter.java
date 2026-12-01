package com.svetlecic.saldo.calendar.domain.converter;

import static java.util.Objects.isNull;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toCollection;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

@Converter
public class WeekdaysConverter implements AttributeConverter<Set<DayOfWeek>, String> {

    @Override
    public String convertToDatabaseColumn(Set<DayOfWeek> weekdays) {
        return isNull(weekdays) ? null : weekdays.stream().sorted().map(DayOfWeek::name).collect(joining(","));
    }

    @Override
    public Set<DayOfWeek> convertToEntityAttribute(String weekdays) {
        return isNull(weekdays) || weekdays.isBlank()
            ? EnumSet.noneOf(DayOfWeek.class)
            : Arrays.stream(weekdays.split(","))
                .map(String::trim)
                .map(DayOfWeek::valueOf)
                .collect(toCollection(() -> EnumSet.noneOf(DayOfWeek.class)));
    }
}
