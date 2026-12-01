package com.svetlecic.saldo.overview.dto;

import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.settlement.dto.SettlementResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

@Schema(description = "Everything the dashboard shows")
public record OverviewResponse(
    @Schema(description = "Today", example = "2026-10-13")
    LocalDate today,
    @Schema(description = "Open balance, positive when I owe", example = "3.95")
    BigDecimal balance,
    @Schema(description = "First day of the open period", example = "2026-10-13")
    LocalDate openFrom,
    @Schema(description = "Open trips the colleague drove", example = "1")
    long colleagueTrips,
    @Schema(description = "Open trips I drove", example = "0")
    long myTrips,
    @Schema(description = "Latest settlement", nullable = true)
    @Nullable SettlementResponse lastSettlement,
    @Schema(description = "Today with its trip")
    DayResponse todayDay,
    @Schema(description = "Rest of the current month")
    ProjectionResponse projection,
    @Schema(description = "This month and the next five")
    List<MonthResponse> months,
    @Schema(description = "Diesel price")
    FuelPriceStateResponse fuel) {

}
