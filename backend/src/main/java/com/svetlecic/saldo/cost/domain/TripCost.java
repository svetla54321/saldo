package com.svetlecic.saldo.cost.domain;

import java.math.BigDecimal;

public record TripCost(
    BigDecimal km,
    BigDecimal liters,
    BigDecimal fuelPrice,
    BigDecimal fuel,
    BigDecimal tollPerPass,
    int passes,
    BigDecimal toll,
    BigDecimal total,
    BigDecimal myShare,
    BigDecimal paidByMe,
    BigDecimal myNet) {

}
