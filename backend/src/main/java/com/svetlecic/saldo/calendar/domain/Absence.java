package com.svetlecic.saldo.calendar.domain;

import com.svetlecic.saldo.calendar.domain.converter.AbsenceTypeConverter;
import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.common.domain.converter.PersonConverter;
import com.svetlecic.saldo.common.persistence.BaseEntity;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Absence extends BaseEntity {

    @Convert(converter = PersonConverter.class)
    private Person person;

    @Convert(converter = AbsenceTypeConverter.class)
    private AbsenceType type;

    private LocalDate startDate;

    private LocalDate endDate;

    private @Nullable String note;

    public Absence(Person person, AbsenceType type, LocalDate startDate, LocalDate endDate, @Nullable String note) {
        this.person = person;
        this.type = type;
        this.startDate = startDate;
        this.endDate = endDate;
        this.note = note;
    }

    public boolean covers(LocalDate day) {
        return !day.isBefore(startDate) && !day.isAfter(endDate);
    }
}
