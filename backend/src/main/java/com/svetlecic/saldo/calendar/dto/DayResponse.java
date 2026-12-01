package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.calendar.domain.AbsenceType;
import com.svetlecic.saldo.calendar.domain.DayKind;
import com.svetlecic.saldo.calendar.domain.Direction;
import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "One calendar day with its trip and cost")
public record DayResponse(
    @Schema(description = "Day", example = "2026-10-13")
    LocalDate day,
    @Schema(description = "What the day is")
    DayKind kind,
    @Schema(description = "Whether the weekly schedule has a trip on this day")
    boolean scheduled,
    @Schema(description = "Public holiday name", nullable = true)
    @Nullable String holidayName,
    @Schema(description = "Absence type", nullable = true)
    @Nullable AbsenceType absenceType,
    @Schema(description = "Who is absent", nullable = true)
    @Nullable Person absentPerson,
    @Schema(description = "Who drove", nullable = true)
    @Nullable Person driver,
    @Schema(description = "Both ways or one way", nullable = true)
    @Nullable Direction direction,
    @Schema(description = "Entry that overrides the schedule", nullable = true)
    @Nullable DayEntryResponse entry,
    @Schema(description = "Whether a settlement covers this day")
    boolean locked,
    @Schema(description = "Whether the day is after today")
    boolean future,
    @Schema(description = "Whether a trip was entered on a holiday or during an absence")
    boolean conflict,
    @Schema(description = "Trip cost, missing when there was no trip", nullable = true)
    @Nullable CostResponse cost) {

}
