package com.svetlecic.saldo.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Settings to save")
public record SettingsRequest(
    @Schema(description = "First tracked day", example = "2026-10-13", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate trackingStart,
    @Schema(description = "Balance on the first day, positive when I owe", example = "0.00",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal openingBalance,
    @Schema(description = "My share of each shared trip", example = "0.5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal myShare,
    @Schema(description = "Apply small fuel price changes without asking")
    boolean fuelAutoApply) {

}
