package com.svetlecic.saldo.pricing.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

@Schema(description = "Current diesel price and the latest proposal")
public record FuelPriceStateResponse(
    @Schema(description = "Price valid today")
    FuelPriceResponse current,
    @Schema(description = "Fetched price waiting for a decision", nullable = true)
    @Nullable FuelPriceResponse proposal,
    @Schema(description = "Last automatic check", nullable = true)
    @Nullable Instant lastCheckAt,
    @Schema(description = "Whether the last check failed")
    boolean lastCheckFailed) {

}
