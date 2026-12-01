package com.svetlecic.saldo.settlement.domain;

import com.svetlecic.saldo.calendar.domain.Direction;
import com.svetlecic.saldo.calendar.domain.converter.DirectionConverter;
import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.common.domain.converter.PersonConverter;
import com.svetlecic.saldo.common.persistence.BaseEntity;
import com.svetlecic.saldo.cost.domain.TripCost;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SettlementLine extends BaseEntity {

    private Long settlementId;

    private LocalDate day;

    @Convert(converter = PersonConverter.class)
    private Person driver;

    @Convert(converter = DirectionConverter.class)
    private Direction direction;

    private BigDecimal km;

    private BigDecimal liters;

    private BigDecimal fuelPrice;

    private BigDecimal fuel;

    private BigDecimal tollPerPass;

    private int passes;

    private BigDecimal toll;

    private BigDecimal total;

    private BigDecimal myShare;

    private BigDecimal paidByMe;

    private BigDecimal myNet;

    public SettlementLine(Long settlementId, LocalDate day, Person driver, Direction direction, TripCost cost) {
        this.settlementId = settlementId;
        this.day = day;
        this.driver = driver;
        this.direction = direction;
        this.km = cost.km();
        this.liters = cost.liters();
        this.fuelPrice = cost.fuelPrice();
        this.fuel = cost.fuel();
        this.tollPerPass = cost.tollPerPass();
        this.passes = cost.passes();
        this.toll = cost.toll();
        this.total = cost.total();
        this.myShare = cost.myShare();
        this.paidByMe = cost.paidByMe();
        this.myNet = cost.myNet();
    }

    public TripCost toTripCost() {
        return new TripCost(km, liters, fuelPrice, fuel, tollPerPass, passes, toll, total, myShare, paidByMe, myNet);
    }
}
