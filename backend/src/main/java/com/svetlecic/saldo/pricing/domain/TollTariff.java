package com.svetlecic.saldo.pricing.domain;

import com.svetlecic.saldo.common.persistence.BaseEntity;
import com.svetlecic.saldo.pricing.domain.converter.TollProfileConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TollTariff extends BaseEntity {

    @Convert(converter = TollProfileConverter.class)
    private TollProfile profile;

    private LocalDate validFrom;

    private BigDecimal baseOneWay;

    private BigDecimal discount;

    private @Nullable BigDecimal seasonalDiscount;

    public TollRate toRate() {
        return new TollRate(baseOneWay, discount, seasonalDiscount);
    }
}
