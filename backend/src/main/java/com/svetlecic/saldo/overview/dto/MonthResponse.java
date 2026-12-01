package com.svetlecic.saldo.overview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "My share in one month")
public record MonthResponse(
    @Schema(description = "Year", example = "2026")
    int year,
    @Schema(description = "Month, 1 to 12", example = "11")
    int month,
    @Schema(description = "Share of trips up to today", example = "26.27")
    BigDecimal done,
    @Schema(description = "Share of scheduled trips after today", example = "22.51")
    BigDecimal projected,
    @Schema(description = "Both together, rounded once", example = "48.78")
    BigDecimal total,
    @Schema(description = "Trips in the month, past and planned", example = "13")
    long trips) {

}
