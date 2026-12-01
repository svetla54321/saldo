package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.persistence.BaseEntity;
import com.svetlecic.saldo.pricing.domain.converter.FuelPriceSourceConverter;
import com.svetlecic.saldo.pricing.domain.converter.FuelPriceStatusConverter;
import com.svetlecic.saldo.pricing.domain.converter.FuelTypeConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FuelPrice extends BaseEntity {

    @Convert(converter = FuelTypeConverter.class)
    private FuelType fuelType;

    private LocalDate validFrom;

    private BigDecimal price;

    @Convert(converter = FuelPriceSourceConverter.class)
    private FuelPriceSource source;

    @Convert(converter = FuelPriceStatusConverter.class)
    private FuelPriceStatus status;

    private @Nullable Instant fetchedAt;

    private FuelPrice(FuelType fuelType, LocalDate validFrom, BigDecimal price, FuelPriceSource source,
        FuelPriceStatus status, @Nullable Instant fetchedAt) {
        this.fuelType = fuelType;
        this.validFrom = validFrom;
        this.price = price;
        this.source = source;
        this.status = status;
        this.fetchedAt = fetchedAt;
    }

    public static FuelPrice manual(FuelType fuelType, LocalDate validFrom, BigDecimal price) {
        return new FuelPrice(fuelType, validFrom, price, FuelPriceSource.MANUAL, FuelPriceStatus.ACTIVE, null);
    }

    public static FuelPrice fetched(FuelType fuelType, LocalDate validFrom, BigDecimal price, FuelPriceStatus status,
        Instant fetchedAt) {
        return new FuelPrice(fuelType, validFrom, price, FuelPriceSource.MINISTRY, status, fetchedAt);
    }

    public void replaceWith(FuelPrice other) {
        this.price = other.price;
        this.source = other.source;
        this.fetchedAt = other.fetchedAt;
    }

    public void accept() {
        this.status = FuelPriceStatus.ACTIVE;
    }

    public void reject() {
        this.status = FuelPriceStatus.REJECTED;
    }

    public boolean isProposed() {
        return FuelPriceStatus.PROPOSED.equals(status);
    }

    public boolean isActive() {
        return FuelPriceStatus.ACTIVE.equals(status);
    }
}
