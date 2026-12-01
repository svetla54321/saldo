package com.svetlecic.saldo.common.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.common.domain.Person;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PersonConverter implements AttributeConverter<Person, String> {

    @Override
    public String convertToDatabaseColumn(Person value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public Person convertToEntityAttribute(String code) {
        return isNull(code) ? null : Person.fromCode(code);
    }
}
