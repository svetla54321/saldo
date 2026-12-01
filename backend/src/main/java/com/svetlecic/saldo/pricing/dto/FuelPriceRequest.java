package com.svetlecic.saldo.pricing.dto;

import com.svetlecic.saldo.pricing.domain.FuelType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Fuel price to set from a day")
public record FuelPriceRequest(
    @Schema(description = "Fuel", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull FuelType fuelType,
    @Schema(description = "First day it applies to", example = "2026-10-20", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate validFrom,
    @Schema(description = "Price per liter", example = "1.79", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal price) {

}
