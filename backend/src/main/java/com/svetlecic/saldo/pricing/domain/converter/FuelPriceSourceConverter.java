package com.svetlecic.saldo.pricing.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.pricing.domain.FuelPriceSource;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class FuelPriceSourceConverter implements AttributeConverter<FuelPriceSource, String> {

    @Override
    public String convertToDatabaseColumn(FuelPriceSource value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public FuelPriceSource convertToEntityAttribute(String code) {
        return isNull(code) ? null : FuelPriceSource.fromCode(code);
    }
}
