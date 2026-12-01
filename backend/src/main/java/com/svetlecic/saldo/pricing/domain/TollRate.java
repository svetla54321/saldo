package com.svetlecic.saldo.pricing.domain;

import static java.util.Objects.nonNull;

import com.svetlecic.saldo.cost.helper.TripCostCalculator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import org.jspecify.annotations.Nullable;

public record TollRate(
    BigDecimal baseOneWay,
    BigDecimal discount,
    @Nullable BigDecimal seasonalDiscount) {

    public BigDecimal discountOn(LocalDate day) {
        return nonNull(seasonalDiscount) && isSeason(day) ? seasonalDiscount : discount;
    }

    public BigDecimal perPassOn(LocalDate day) {
        return TripCostCalculator.tollPerPass(baseOneWay, discountOn(day));
    }

    private static boolean isSeason(LocalDate day) {
        var month = day.getMonth();
        return month.compareTo(Month.NOVEMBER) >= 0 || month.compareTo(Month.MARCH) <= 0;
    }

}
