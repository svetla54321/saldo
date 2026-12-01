package com.svetlecic.saldo.pricing.dto;

import com.svetlecic.saldo.pricing.domain.TollProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "ENC tariff valid from a day")
public record TollTariffResponse(
    @Schema(description = "ENC discount model")
    TollProfile profile,
    @Schema(description = "First day it applies to", example = "2026-01-01")
    LocalDate validFrom,
    @Schema(description = "Toll for one pass without discount", example = "1.70")
    BigDecimal baseOneWay,
    @Schema(description = "Discount as a fraction", example = "0.2174")
    BigDecimal discount,
    @Schema(description = "Discount from 1 November to 31 March", example = "0.3348", nullable = true)
    @Nullable BigDecimal seasonalDiscount,
    @Schema(description = "One pass with the discount valid today", example = "1.33")
    BigDecimal perPassToday) {

}
