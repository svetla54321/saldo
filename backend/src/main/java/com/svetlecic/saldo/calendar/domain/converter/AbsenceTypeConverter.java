package com.svetlecic.saldo.calendar.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.calendar.domain.AbsenceType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AbsenceTypeConverter implements AttributeConverter<AbsenceType, String> {

    @Override
    public String convertToDatabaseColumn(AbsenceType value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public AbsenceType convertToEntityAttribute(String code) {
        return isNull(code) ? null : AbsenceType.fromCode(code);
    }
}
