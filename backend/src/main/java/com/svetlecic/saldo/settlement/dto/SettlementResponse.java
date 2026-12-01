package com.svetlecic.saldo.settlement.dto;

import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

@Schema(description = "A payment that settled the trips up to a day")
public record SettlementResponse(
    @Schema(description = "Settlement id", example = "1")
    long id,
    @Schema(description = "Last day covered", example = "2026-10-31")
    LocalDate cutoffDate,
    @Schema(description = "Balance on the last day, positive when I owed", example = "29.66")
    BigDecimal amountDue,
    @Schema(description = "Amount paid", example = "30.00")
    BigDecimal amountPaid,
    @Schema(description = "Day of the payment", example = "2026-11-02")
    LocalDate paidOn,
    @Schema(description = "Who paid")
    Person payer,
    @Schema(description = "Balance carried into the next period", example = "-0.34")
    BigDecimal carryOver,
    @Schema(description = "Note", nullable = true)
    @Nullable String note,
    @Schema(description = "Trips covered", example = "8")
    long tripCount) {

}
