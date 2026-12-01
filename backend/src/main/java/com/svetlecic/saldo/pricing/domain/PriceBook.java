package com.svetlecic.saldo.pricing.domain;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.pricing.exception.PricingDataMissingException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

public record PriceBook(
    NavigableMap<LocalDate, BigDecimal> roundTripKm,
    Map<Person, VehicleRates> vehicles,
    Map<FuelType, NavigableMap<LocalDate, BigDecimal>> fuelPrices,
    Map<TollProfile, NavigableMap<LocalDate, TollRate>> tollRates) {

    public BigDecimal roundTripKmOn(LocalDate day) {
        return valueOn(roundTripKm, day, "route distance");
    }

    public VehicleRates vehicleOf(Person owner) {
        var vehicle = vehicles.get(owner);
        if (isNull(vehicle)) {
            throw new PricingDataMissingException("vehicle of " + owner.getCode());
        }
        return vehicle;
    }

    public BigDecimal fuelPriceOn(FuelType fuelType, LocalDate day) {
        return valueOn(fuelPrices.getOrDefault(fuelType, new TreeMap<>()), day, fuelType.getCode() + " price");
    }

    public TollRate tollRateOn(TollProfile profile, LocalDate day) {
        return valueOn(tollRates.getOrDefault(profile, new TreeMap<>()), day, profile.getCode() + " toll tariff");
    }

    static <T> T valueOn(NavigableMap<LocalDate, T> values, LocalDate day, String what) {
        var entry = values.floorEntry(day);
        if (isNull(entry)) {
            entry = values.firstEntry();
        }
        if (isNull(entry)) {
            throw new PricingDataMissingException(what);
        }
        return entry.getValue();
    }
}
