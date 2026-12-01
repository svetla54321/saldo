package com.svetlecic.saldo.settings.domain;

import com.svetlecic.saldo.common.persistence.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@Table(name = "app_settings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppSettings extends BaseEntity {

    private LocalDate trackingStart;

    private BigDecimal openingBalance;

    private BigDecimal myShare;

    private boolean fuelAutoApply;

    private @Nullable Instant lastFuelCheckAt;

    private boolean lastFuelCheckFailed;

    public void update(LocalDate trackingStart, BigDecimal openingBalance, BigDecimal myShare, boolean fuelAutoApply) {
        this.trackingStart = trackingStart;
        this.openingBalance = openingBalance;
        this.myShare = myShare;
        this.fuelAutoApply = fuelAutoApply;
    }

    public void recordFuelCheck(Instant checkedAt, boolean failed) {
        this.lastFuelCheckAt = checkedAt;
        this.lastFuelCheckFailed = failed;
    }

    public boolean changesOpeningState(LocalDate newTrackingStart, BigDecimal newOpeningBalance) {
        return !trackingStart.equals(newTrackingStart) || openingBalance.compareTo(newOpeningBalance) != 0;
    }
}
