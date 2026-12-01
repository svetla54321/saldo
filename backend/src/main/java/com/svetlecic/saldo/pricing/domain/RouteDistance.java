package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.persistence.BaseEntity;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RouteDistance extends BaseEntity {

    private LocalDate validFrom;

    private BigDecimal roundTripKm;

    public RouteDistance(LocalDate validFrom, BigDecimal roundTripKm) {
        this.validFrom = validFrom;
        this.roundTripKm = roundTripKm;
    }

    public void changeRoundTripKm(BigDecimal roundTripKm) {
        this.roundTripKm = roundTripKm;
    }
}
