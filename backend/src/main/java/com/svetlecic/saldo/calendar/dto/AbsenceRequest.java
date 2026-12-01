package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.calendar.domain.AbsenceType;
import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "Absence to add")
public record AbsenceRequest(
    @Schema(description = "Who is absent", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull Person person,
    @Schema(description = "Kind of absence", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull AbsenceType type,
    @Schema(description = "First day", example = "2026-12-28", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate startDate,
    @Schema(description = "Last day", example = "2026-12-31", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate endDate,
    @Schema(description = "Note", nullable = true)
    @Nullable String note) {

}
