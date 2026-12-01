package com.svetlecic.saldo.pricing.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NavigableMap;

public record VehicleRates(
    String name,
    FuelType fuelType,
    TollProfile tollProfile,
    NavigableMap<LocalDate, BigDecimal> litersPer100km) {

    public BigDecimal litersPer100kmOn(LocalDate day) {
        return PriceBook.valueOn(litersPer100km, day, "consumption of " + name);
    }

}
