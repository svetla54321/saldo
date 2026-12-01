package com.svetlecic.saldo.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Round trip distance valid from a day")
public record RouteDistanceResponse(
    @Schema(description = "First day it applies to", example = "2026-10-13")
    LocalDate validFrom,
    @Schema(description = "Kilometers there and back", example = "75.0")
    BigDecimal roundTripKm) {

}
