package com.svetlecic.saldo.settlement.dto;

import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.common.domain.Person;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "What a settlement up to a day would cover")
public record SettlementPreviewResponse(
    @Schema(description = "First open day", example = "2026-10-13")
    LocalDate openFrom,
    @Schema(description = "Last day covered", example = "2026-10-31")
    LocalDate cutoffDate,
    @Schema(description = "Balance carried from the previous settlement or the opening balance", example = "0.00")
    BigDecimal carryIn,
    @Schema(description = "Balance on the last day, positive when I owe", example = "29.66")
    BigDecimal amountDue,
    @Schema(description = "Who has to pay")
    Person payer,
    @Schema(description = "Trips that would be settled")
    List<DayResponse> trips) {

}
