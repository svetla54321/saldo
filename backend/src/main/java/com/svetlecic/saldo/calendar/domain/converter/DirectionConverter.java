package com.svetlecic.saldo.calendar.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.calendar.domain.Direction;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class DirectionConverter implements AttributeConverter<Direction, String> {

    @Override
    public String convertToDatabaseColumn(Direction value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public Direction convertToEntityAttribute(String code) {
        return isNull(code) ? null : Direction.fromCode(code);
    }
}
