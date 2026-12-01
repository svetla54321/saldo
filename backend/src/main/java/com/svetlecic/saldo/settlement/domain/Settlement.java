package com.svetlecic.saldo.settlement.domain;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.common.domain.converter.PersonConverter;
import com.svetlecic.saldo.common.persistence.BaseEntity;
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
public class Settlement extends BaseEntity {

    private LocalDate cutoffDate;

    private BigDecimal amountDue;

    private BigDecimal amountPaid;

    private LocalDate paidOn;

    @Convert(converter = PersonConverter.class)
    private Person payer;

    private BigDecimal carryOver;

    private @Nullable String note;

    public Settlement(LocalDate cutoffDate, BigDecimal amountDue, BigDecimal amountPaid, LocalDate paidOn,
        @Nullable String note) {
        this.cutoffDate = cutoffDate;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.paidOn = paidOn;
        this.payer = amountDue.signum() >= 0 ? Person.ME : Person.COLLEAGUE;
        this.carryOver = Person.ME.equals(payer) ? amountDue.subtract(amountPaid) : amountDue.add(amountPaid);
        this.note = note;
    }
}
