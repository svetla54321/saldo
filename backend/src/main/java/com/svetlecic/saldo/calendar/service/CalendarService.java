package com.svetlecic.saldo.calendar.service;

import com.svetlecic.saldo.calendar.domain.DateRange;
import com.svetlecic.saldo.calendar.domain.DayChoice;
import com.svetlecic.saldo.calendar.domain.DayEntry;
import com.svetlecic.saldo.calendar.dto.DayEntryRequest;
import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.calendar.dto.HolidayResponse;
import com.svetlecic.saldo.calendar.exception.DayBeforeTrackingStartException;
import com.svetlecic.saldo.calendar.exception.DayLockedException;
import com.svetlecic.saldo.calendar.helper.HolidayCalendar;
import com.svetlecic.saldo.calendar.mapper.CalendarMapper;
import com.svetlecic.saldo.calendar.repository.DayEntryRepository;
import com.svetlecic.saldo.calendar.validator.DateRangeValidator;
import com.svetlecic.saldo.calendar.validator.DayEntryValidator;
import com.svetlecic.saldo.settings.service.SettingsService;
import com.svetlecic.saldo.settlement.domain.Settlement;
import com.svetlecic.saldo.settlement.repository.SettlementRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalendarService {

    private final DayPlanner dayPlanner;
    private final DayEntryRepository dayEntryRepository;
    private final SettlementRepository settlementRepository;
    private final SettingsService settingsService;
    private final CalendarMapper calendarMapper;
    private final DateRangeValidator dateRangeValidator;
    private final DayEntryValidator dayEntryValidator;

    @Transactional(readOnly = true)
    public List<DayResponse> getCalendar(@NonNull LocalDate from, @NonNull LocalDate to) {

        dateRangeValidator.validate(new DateRange(from, to));
        return calendarMapper.toDayResponses(dayPlanner.plan(from, to));
    }

    @Transactional
    public DayResponse saveDay(@NonNull LocalDate day, @NonNull DayEntryRequest request) {

        dayEntryValidator.validate(request);
        ensureEditable(day);
        var choice = toChoice(request);
        dayEntryRepository.findByDay(day)
            .ifPresentOrElse(entry -> entry.apply(choice), () -> dayEntryRepository.save(new DayEntry(day, choice)));
        dayEntryRepository.flush();
        log.info("Saved day {} as {}", day, choice.status().getCode());
        return getDay(day);
    }

    @Transactional
    public DayResponse resetDay(@NonNull LocalDate day) {

        ensureEditable(day);
        if (dayEntryRepository.deleteByDay(day) > 0) {
            log.info("Reset day {} to the schedule", day);
        }
        return getDay(day);
    }

    @Transactional(readOnly = true)
    public DayResponse previewDay(@NonNull LocalDate day, @NonNull DayEntryRequest request) {

        dayEntryValidator.validate(request);
        return calendarMapper.toDayResponse(dayPlanner.preview(day, toChoice(request)));
    }

    public List<HolidayResponse> getHolidays(int year) {

        return HolidayCalendar.holidaysOf(year).entrySet().stream()
            .map(holiday -> calendarMapper.toHolidayResponse(holiday.getKey(), holiday.getValue()))
            .toList();
    }

    private DayResponse getDay(LocalDate day) {
        return calendarMapper.toDayResponse(dayPlanner.plan(day, day).getFirst());
    }

    private DayChoice toChoice(DayEntryRequest request) {
        var choice = calendarMapper.toDayChoice(request);
        return choice.isDriven() ? choice : DayChoice.skipped(choice.note());
    }

    private void ensureEditable(LocalDate day) {
        var trackingStart = settingsService.findSettings().getTrackingStart();
        if (day.isBefore(trackingStart)) {
            throw new DayBeforeTrackingStartException(day, trackingStart);
        }
        var lockedUntil = settlementRepository.findFirstByOrderByCutoffDateDesc().map(Settlement::getCutoffDate);
        if (lockedUntil.filter(cutoff -> !day.isAfter(cutoff)).isPresent()) {
            throw new DayLockedException(day);
        }
    }
}
