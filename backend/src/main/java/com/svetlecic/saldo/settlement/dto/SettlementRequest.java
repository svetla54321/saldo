package com.svetlecic.saldo.settlement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "Payment that settles every trip up to a day")
public record SettlementRequest(
    @Schema(description = "Last day covered by the payment", example = "2026-10-31",
        requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate cutoffDate,
    @Schema(description = "Amount paid", example = "30.00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull BigDecimal amountPaid,
    @Schema(description = "Day of the payment", example = "2026-11-02", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull LocalDate paidOn,
    @Schema(description = "Note", nullable = true)
    @Nullable String note) {

}
