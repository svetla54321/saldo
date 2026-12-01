package com.svetlecic.saldo.pricing.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.pricing.domain.FuelType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class FuelTypeConverter implements AttributeConverter<FuelType, String> {

    @Override
    public String convertToDatabaseColumn(FuelType value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public FuelType convertToEntityAttribute(String code) {
        return isNull(code) ? null : FuelType.fromCode(code);
    }
}
