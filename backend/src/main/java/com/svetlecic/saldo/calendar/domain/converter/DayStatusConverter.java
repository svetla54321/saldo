package com.svetlecic.saldo.calendar.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.calendar.domain.DayStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class DayStatusConverter implements AttributeConverter<DayStatus, String> {

    @Override
    public String convertToDatabaseColumn(DayStatus value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public DayStatus convertToEntityAttribute(String code) {
        return isNull(code) ? null : DayStatus.fromCode(code);
    }
}
