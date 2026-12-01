package com.svetlecic.saldo.calendar.mapper;

import com.svetlecic.saldo.calendar.domain.Absence;
import com.svetlecic.saldo.calendar.domain.DayChoice;
import com.svetlecic.saldo.calendar.domain.PlannedDay;
import com.svetlecic.saldo.calendar.domain.ScheduleRule;
import com.svetlecic.saldo.calendar.dto.AbsenceResponse;
import com.svetlecic.saldo.calendar.dto.CostResponse;
import com.svetlecic.saldo.calendar.dto.DayEntryRequest;
import com.svetlecic.saldo.calendar.dto.DayEntryResponse;
import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.calendar.dto.HolidayResponse;
import com.svetlecic.saldo.calendar.dto.ScheduleRuleResponse;
import com.svetlecic.saldo.cost.domain.TripCost;
import java.time.LocalDate;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface CalendarMapper {

    @Mapping(target = "driver", source = "trip.driver")
    @Mapping(target = "direction", source = "trip.direction")
    @Mapping(target = "conflict", expression = "java(plannedDay.isConflict())")
    DayResponse toDayResponse(PlannedDay plannedDay);

    List<DayResponse> toDayResponses(List<PlannedDay> plannedDays);

    DayEntryResponse toDayEntryResponse(DayChoice choice);

    CostResponse toCostResponse(TripCost cost);

    DayChoice toDayChoice(DayEntryRequest request);

    AbsenceResponse toAbsenceResponse(Absence absence);

    List<AbsenceResponse> toAbsenceResponses(List<Absence> absences);

    ScheduleRuleResponse toScheduleRuleResponse(ScheduleRule rule);

    List<ScheduleRuleResponse> toScheduleRuleResponses(List<ScheduleRule> rules);

    HolidayResponse toHolidayResponse(LocalDate day, String name);
}
