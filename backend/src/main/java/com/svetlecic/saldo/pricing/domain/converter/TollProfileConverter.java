package com.svetlecic.saldo.pricing.domain.converter;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.pricing.domain.TollProfile;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class TollProfileConverter implements AttributeConverter<TollProfile, String> {

    @Override
    public String convertToDatabaseColumn(TollProfile value) {
        return isNull(value) ? null : value.getCode();
    }

    @Override
    public TollProfile convertToEntityAttribute(String code) {
        return isNull(code) ? null : TollProfile.fromCode(code);
    }
}
