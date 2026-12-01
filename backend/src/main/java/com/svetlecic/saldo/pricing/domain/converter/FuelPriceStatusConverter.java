package com.svetlecic.saldo.pricing.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.pricing.domain.FuelPriceStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class FuelPriceStatusConverter implements AttributeConverter<FuelPriceStatus, String> {

    @Override
    public String convertToDatabaseColumn(FuelPriceStatus value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public FuelPriceStatus convertToEntityAttribute(String code) {
        return isNull(code) ? null : FuelPriceStatus.fromCode(code);
    }
}
