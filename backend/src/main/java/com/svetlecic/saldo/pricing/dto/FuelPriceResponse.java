package com.svetlecic.saldo.pricing.dto;

import com.svetlecic.saldo.pricing.domain.FuelPriceSource;
import com.svetlecic.saldo.pricing.domain.FuelPriceStatus;
import com.svetlecic.saldo.pricing.domain.FuelType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "Fuel price valid from a day, or a proposal")
public record FuelPriceResponse(
    @Schema(description = "Price id", example = "3")
    long id,
    @Schema(description = "Fuel")
    FuelType fuelType,
    @Schema(description = "First day it applies to", example = "2026-10-06")
    LocalDate validFrom,
    @Schema(description = "Price per liter", example = "1.84")
    BigDecimal price,
    @Schema(description = "Where the price came from")
    FuelPriceSource source,
    @Schema(description = "Active, proposed or rejected")
    FuelPriceStatus status,
    @Schema(description = "When it was fetched, for fetched prices", nullable = true)
    @Nullable Instant fetchedAt) {

}
