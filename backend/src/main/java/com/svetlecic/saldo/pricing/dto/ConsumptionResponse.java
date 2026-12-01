package com.svetlecic.saldo.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Consumption valid from a day")
public record ConsumptionResponse(
    @Schema(description = "First day it applies to", example = "2026-10-13")
    LocalDate validFrom,
    @Schema(description = "Liters per 100 km", example = "3.8")
    BigDecimal litersPer100km) {

}
