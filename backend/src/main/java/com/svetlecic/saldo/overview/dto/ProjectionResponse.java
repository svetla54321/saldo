package com.svetlecic.saldo.overview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Expected change of the balance until the end of the month")
public record ProjectionResponse(
    @Schema(description = "Amount, positive when I will owe more", example = "15.81")
    BigDecimal amount,
    @Schema(description = "Planned trips", example = "4")
    long trips,
    @Schema(description = "Last day included", example = "2026-10-31")
    LocalDate until) {

}
