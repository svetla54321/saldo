package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.calendar.domain.converter.DayStatusConverter;
import com.svetlecic.saldo.calendar.domain.converter.DirectionConverter;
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
public class DayEntry extends BaseEntity {

    private LocalDate day;

    @Convert(converter = DayStatusConverter.class)
    private DayStatus status;

    @Convert(converter = PersonConverter.class)
    private @Nullable Person driver;

    @Convert(converter = DirectionConverter.class)
    private @Nullable Direction direction;

    private @Nullable BigDecimal km;

    @Convert(converter = PersonConverter.class)
    private @Nullable Person tollPayer;

    private @Nullable BigDecimal fuelAmount;

    private @Nullable BigDecimal tollAmount;

    private @Nullable String note;

    public DayEntry(LocalDate day, DayChoice choice) {
        this.day = day;
        apply(choice);
    }

    public void apply(DayChoice choice) {
        this.status = choice.status();
        this.driver = choice.driver();
        this.direction = choice.direction();
        this.km = choice.km();
        this.tollPayer = choice.tollPayer();
        this.fuelAmount = choice.fuelAmount();
        this.tollAmount = choice.tollAmount();
        this.note = choice.note();
    }

    public DayChoice toChoice() {
        return new DayChoice(status, driver, direction, km, tollPayer, fuelAmount, tollAmount, note);
    }
}
