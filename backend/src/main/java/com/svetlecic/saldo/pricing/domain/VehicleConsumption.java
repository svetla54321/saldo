package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehicleConsumption extends BaseEntity {

    private Long vehicleId;

    private LocalDate validFrom;

    @Column(name = "liters_per_100km")
    private BigDecimal litersPer100km;

    public VehicleConsumption(Long vehicleId, LocalDate validFrom, BigDecimal litersPer100km) {
        this.vehicleId = vehicleId;
        this.validFrom = validFrom;
        this.litersPer100km = litersPer100km;
    }

    public void changeLitersPer100km(BigDecimal litersPer100km) {
        this.litersPer100km = litersPer100km;
    }
}
