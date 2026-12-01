package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Schema(description = "Weekly schedule valid in a period")
public record ScheduleRuleResponse(
    @Schema(description = "Rule id", example = "1")
    long id,
    @Schema(description = "First day", example = "2026-10-13")
    LocalDate validFrom,
    @Schema(description = "Last day, empty while it is the current schedule", nullable = true)
    @Nullable LocalDate validTo,
    @Schema(description = "Days of the week with a shared trip")
    List<DayOfWeek> weekdays,
    @Schema(description = "Who usually drives")
    Person driver) {

}
