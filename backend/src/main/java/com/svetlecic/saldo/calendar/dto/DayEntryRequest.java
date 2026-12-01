package com.svetlecic.saldo.calendar.dto;

import com.svetlecic.saldo.calendar.domain.DayStatus;
import com.svetlecic.saldo.calendar.domain.Direction;
import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

@Schema(description = "What happened on a day")
public record DayEntryRequest(
    @Schema(description = "Driven or skipped", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull DayStatus status,
    @Schema(description = "Who drove, required when driven", nullable = true)
    @Nullable Person driver,
    @Schema(description = "Both ways or one way, required when driven", nullable = true)
    @Nullable Direction direction,
    @Schema(description = "Kilometers instead of the route distance", example = "82.0", nullable = true)
    @Nullable BigDecimal km,
    @Schema(description = "Who paid the toll, the driver when empty", nullable = true)
    @Nullable Person tollPayer,
    @Schema(description = "Fuel cost instead of the calculated one", nullable = true)
    @Nullable BigDecimal fuelAmount,
    @Schema(description = "Toll cost instead of the calculated one", nullable = true)
    @Nullable BigDecimal tollAmount,
    @Schema(description = "Note", nullable = true)
    @Nullable String note) {

}
