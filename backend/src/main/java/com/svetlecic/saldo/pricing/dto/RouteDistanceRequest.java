package com.svetlecic.saldo.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Round trip distance to set from a day")
public record RouteDistanceRequest(
    @Schema(description = "First day it applies to", example = "2026-11-01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate validFrom,
    @Schema(description = "Kilometers there and back", example = "78.5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal roundTripKm) {

}
