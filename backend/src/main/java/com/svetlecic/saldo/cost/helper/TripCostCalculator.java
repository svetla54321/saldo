package com.svetlecic.saldo.cost.helper;

import static java.util.Objects.requireNonNullElse;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.cost.domain.TripCost;
import com.svetlecic.saldo.cost.domain.TripCostInput;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TripCostCalculator {

    public static final int PRECISE_SCALE = 6;
    public static final int MONEY_SCALE = 2;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public static TripCost calculate(@NonNull TripCostInput input) {
        var liters = precise(input.km().multiply(input.litersPer100km()).divide(HUNDRED, PRECISE_SCALE, RoundingMode.HALF_UP));
        var fuel = precise(requireNonNullElse(input.fuelAmount(), liters.multiply(input.fuelPrice())));
        var toll = money(requireNonNullElse(input.tollAmount(), input.tollPerPass().multiply(BigDecimal.valueOf(input.passes()))));
        var total = precise(fuel.add(toll));
        var myShare = precise(total.multiply(input.myShare()));
        var paidByMe = precise(paidBy(Person.ME, input.driver(), fuel).add(paidBy(Person.ME, input.tollPayer(), toll)));
        return new TripCost(input.km(), liters, input.fuelPrice(), fuel, input.tollPerPass(), input.passes(), toll, total,
            myShare, paidByMe, precise(myShare.subtract(paidByMe)));
    }

    public static BigDecimal tollPerPass(@NonNull BigDecimal baseOneWay, @NonNull BigDecimal discount) {
        return money(baseOneWay.multiply(BigDecimal.ONE.subtract(discount)));
    }

    public static BigDecimal money(@NonNull BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal precise(@NonNull BigDecimal value) {
        return value.setScale(PRECISE_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal paidBy(Person person, Person payer, BigDecimal amount) {
        return person.equals(payer) ? amount : BigDecimal.ZERO;
    }
}
