package com.svetlecic.saldo.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "Settings")
public record SettingsResponse(
    @Schema(description = "First tracked day", example = "2026-10-13")
    LocalDate trackingStart,
    @Schema(description = "Balance on the first day, positive when I owe", example = "0.00")
    BigDecimal openingBalance,
    @Schema(description = "My share of each shared trip", example = "0.5")
    BigDecimal myShare,
    @Schema(description = "Apply small fuel price changes without asking")
    boolean fuelAutoApply,
    @Schema(description = "Last fuel price check", nullable = true)
    @Nullable Instant lastFuelCheckAt,
    @Schema(description = "Whether the last fuel price check failed")
    boolean lastFuelCheckFailed,
    @Schema(description = "Whether start and opening balance can still change")
    boolean openingStateEditable) {

}
