package com.svetlecic.saldo.cost.domain;

import com.svetlecic.saldo.common.domain.Person;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record TripCostInput(
    BigDecimal km,
    BigDecimal litersPer100km,
    BigDecimal fuelPrice,
    BigDecimal tollPerPass,
    int passes,
    Person driver,
    Person tollPayer,
    BigDecimal myShare,
    @Nullable BigDecimal fuelAmount,
    @Nullable BigDecimal tollAmount) {

}
