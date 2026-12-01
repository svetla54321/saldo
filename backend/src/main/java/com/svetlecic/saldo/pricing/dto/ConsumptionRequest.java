package com.svetlecic.saldo.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Consumption to set from a day")
public record ConsumptionRequest(
    @Schema(description = "First day it applies to", example = "2026-11-01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate validFrom,
    @Schema(description = "Liters per 100 km", example = "4.1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal litersPer100km) {

}
