package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

@Schema(description = "Weekly schedule to use from a day")
public record ScheduleRuleRequest(
    @Schema(description = "First day it applies to", example = "2027-01-04", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate validFrom,
    @Schema(description = "Days of the week with a shared trip", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty Set<@NotNull DayOfWeek> weekdays,
    @Schema(description = "Who usually drives", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull Person driver) {

}
