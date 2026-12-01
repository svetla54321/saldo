package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.calendar.domain.AbsenceType;
import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "An absence")
public record AbsenceResponse(
    @Schema(description = "Absence id", example = "5")
    long id,
    @Schema(description = "Who is absent")
    Person person,
    @Schema(description = "Kind of absence")
    AbsenceType type,
    @Schema(description = "First day", example = "2026-12-28")
    LocalDate startDate,
    @Schema(description = "Last day", example = "2026-12-31")
    LocalDate endDate,
    @Schema(description = "Note", nullable = true)
    @Nullable String note) {

}
