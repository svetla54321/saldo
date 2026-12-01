package com.svetlecic.saldo.overview.service;

import static java.util.stream.Collectors.groupingBy;

import com.svetlecic.saldo.calendar.domain.PlannedDay;
import com.svetlecic.saldo.calendar.mapper.CalendarMapper;
import com.svetlecic.saldo.calendar.service.DayPlanner;
import com.svetlecic.saldo.cost.helper.TripCostCalculator;
import com.svetlecic.saldo.overview.domain.MonthTotal;
import com.svetlecic.saldo.overview.domain.Projection;
import com.svetlecic.saldo.overview.dto.OverviewResponse;
import com.svetlecic.saldo.overview.mapper.OverviewMapper;
import com.svetlecic.saldo.pricing.service.FuelPriceService;
import com.svetlecic.saldo.settlement.service.SettlementService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OverviewService {

    private static final int MONTHS_SHOWN = 6;

    private final DayPlanner dayPlanner;
    private final SettlementService settlementService;
    private final FuelPriceService fuelPriceService;
    private final OverviewMapper overviewMapper;
    private final CalendarMapper calendarMapper;

    @Transactional(readOnly = true)
    public OverviewResponse getOverview() {

        var today = dayPlanner.today();
        var currentMonth = YearMonth.from(today);
        var days = dayPlanner.plan(currentMonth.atDay(1), currentMonth.plusMonths(MONTHS_SHOWN - 1).atEndOfMonth());
        var todayDay = days.stream().filter(day -> day.day().equals(today)).findFirst().orElseThrow();
        var monthEnd = currentMonth.atEndOfMonth();
        var rest = days.stream().filter(PlannedDay::hasCost).filter(day -> day.day().isAfter(today)
            && !day.day().isAfter(monthEnd)).toList();
        var projection = new Projection(sumOf(rest, day -> true), rest.size(), monthEnd);

        var byMonth = days.stream()
            .filter(PlannedDay::hasCost)
            .collect(groupingBy(day -> YearMonth.from(day.day())));
        var months = Stream.iterate(currentMonth, month -> month.plusMonths(1))
            .limit(MONTHS_SHOWN)
            .map(month -> toMonthTotal(month, byMonth.getOrDefault(month, List.of()), today))
            .toList();

        return overviewMapper.toOverviewResponse(today, settlementService.getOpenPeriod(),
            settlementService.findLastSettlement().orElse(null), calendarMapper.toDayResponse(todayDay), projection,
            months, fuelPriceService.getFuelPriceState());
    }

    private static MonthTotal toMonthTotal(YearMonth month, List<PlannedDay> days, LocalDate today) {
        return new MonthTotal(month.getYear(), month.getMonthValue(), sumOf(days, day -> !day.day().isAfter(today)),
            sumOf(days, day -> day.day().isAfter(today)), sumOf(days, day -> true), days.size());
    }

    private static BigDecimal sumOf(List<PlannedDay> days, Predicate<PlannedDay> filter) {
        return TripCostCalculator.money(days.stream()
            .filter(filter)
            .map(day -> day.cost().myNet())
            .reduce(BigDecimal.ZERO, BigDecimal::add));
    }
}
