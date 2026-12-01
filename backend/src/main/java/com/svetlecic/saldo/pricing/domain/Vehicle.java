package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.common.domain.converter.PersonConverter;
import com.svetlecic.saldo.common.persistence.BaseEntity;
import com.svetlecic.saldo.pricing.domain.converter.FuelTypeConverter;
import com.svetlecic.saldo.pricing.domain.converter.TollProfileConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vehicle extends BaseEntity {

    @Convert(converter = PersonConverter.class)
    private Person owner;

    private String name;

    @Convert(converter = FuelTypeConverter.class)
    private FuelType fuelType;

    @Convert(converter = TollProfileConverter.class)
    private TollProfile tollProfile;
}
