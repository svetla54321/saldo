package com.svetlecic.saldo.overview.mapper;

import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.overview.domain.MonthTotal;
import com.svetlecic.saldo.overview.domain.Projection;
import com.svetlecic.saldo.overview.dto.MonthResponse;
import com.svetlecic.saldo.overview.dto.OverviewResponse;
import com.svetlecic.saldo.overview.dto.ProjectionResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.settlement.domain.OpenPeriod;
import com.svetlecic.saldo.settlement.dto.SettlementResponse;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface OverviewMapper {

    @Mapping(target = "today", source = "today")
    @Mapping(target = "balance", source = "period.balance")
    @Mapping(target = "openFrom", source = "period.from")
    @Mapping(target = "colleagueTrips", expression = "java(period.tripCountBy(com.svetlecic.saldo.common.domain.Person.COLLEAGUE))")
    @Mapping(target = "myTrips", expression = "java(period.tripCountBy(com.svetlecic.saldo.common.domain.Person.ME))")
    @Mapping(target = "lastSettlement", source = "lastSettlement")
    @Mapping(target = "todayDay", source = "todayDay")
    @Mapping(target = "projection", source = "projection")
    @Mapping(target = "months", source = "months")
    @Mapping(target = "fuel", source = "fuel")
    OverviewResponse toOverviewResponse(LocalDate today, OpenPeriod period, @Nullable SettlementResponse lastSettlement,
        DayResponse todayDay, Projection projection, List<MonthTotal> months, FuelPriceStateResponse fuel);

    ProjectionResponse toProjectionResponse(Projection projection);

    MonthResponse toMonthResponse(MonthTotal monthTotal);
}
