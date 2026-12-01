package com.svetlecic.saldo.calendar.service;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.function.Function.identity;
import static java.util.stream.Collectors.toMap;

import com.svetlecic.saldo.calendar.domain.Absence;
import com.svetlecic.saldo.calendar.domain.DayChoice;
import com.svetlecic.saldo.calendar.domain.DayEntry;
import com.svetlecic.saldo.calendar.domain.DayKind;
import com.svetlecic.saldo.calendar.domain.Direction;
import com.svetlecic.saldo.calendar.domain.PlannedDay;
import com.svetlecic.saldo.calendar.domain.ScheduleRule;
import com.svetlecic.saldo.calendar.domain.Trip;
import com.svetlecic.saldo.calendar.helper.HolidayCalendar;
import com.svetlecic.saldo.calendar.repository.AbsenceRepository;
import com.svetlecic.saldo.calendar.repository.DayEntryRepository;
import com.svetlecic.saldo.calendar.repository.ScheduleRuleRepository;
import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.cost.domain.TripCost;
import com.svetlecic.saldo.cost.domain.TripCostInput;
import com.svetlecic.saldo.cost.helper.TripCostCalculator;
import com.svetlecic.saldo.pricing.domain.PriceBook;
import com.svetlecic.saldo.pricing.service.PricingService;
import com.svetlecic.saldo.settings.service.SettingsService;
import com.svetlecic.saldo.settlement.domain.Settlement;
import com.svetlecic.saldo.settlement.domain.SettlementLine;
import com.svetlecic.saldo.settlement.repository.SettlementLineRepository;
import com.svetlecic.saldo.settlement.repository.SettlementRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DayPlanner {

    private static final BigDecimal TWO = BigDecimal.valueOf(2);

    private final SettingsService settingsService;
    private final PricingService pricingService;
    private final ScheduleRuleRepository scheduleRuleRepository;
    private final AbsenceRepository absenceRepository;
    private final DayEntryRepository dayEntryRepository;
    private final SettlementRepository settlementRepository;
    private final SettlementLineRepository settlementLineRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<PlannedDay> plan(@NonNull LocalDate from, @NonNull LocalDate to) {

        var context = loadContext(from, to);
        var entries = dayEntryRepository.findAllByDayBetween(from, to).stream()
            .collect(toMap(DayEntry::getDay, DayEntry::toChoice));
        return from.datesUntil(to.plusDays(1))
            .map(day -> planDay(day, entries.get(day), context))
            .toList();
    }

    @Transactional(readOnly = true)
    public PlannedDay preview(@NonNull LocalDate day, @NonNull DayChoice choice) {

        return planDay(day, choice, loadContext(day, day));
    }

    public LocalDate today() {

        return LocalDate.now(clock);
    }

    private Context loadContext(LocalDate from, LocalDate to) {
        var settings = settingsService.findSettings();
        var lines = settlementLineRepository.findAllByDayBetween(from, to).stream()
            .collect(toMap(SettlementLine::getDay, identity()));
        var lockedUntil = settlementRepository.findFirstByOrderByCutoffDateDesc().map(Settlement::getCutoffDate).orElse(null);
        return new Context(settings.getTrackingStart(), settings.getMyShare(), LocalDate.now(clock),
            pricingService.loadPriceBook(), scheduleRuleRepository.findAllByOrderByValidFromAsc(),
            absenceRepository.findAllByStartDateLessThanEqualAndEndDateGreaterThanEqual(to, from), lines, lockedUntil);
    }

    private PlannedDay planDay(LocalDate day, @Nullable DayChoice entry, Context context) {
        var holiday = HolidayCalendar.holidayOn(day).orElse(null);
        var absence = context.absences().stream().filter(candidate -> candidate.covers(day)).findFirst().orElse(null);
        var rule = context.rules().stream().filter(candidate -> candidate.appliesTo(day)).findFirst().orElse(null);
        var scheduled = nonNull(rule);
        var future = day.isAfter(context.today());

        if (day.isBefore(context.trackingStart())) {
            return planned(day, DayKind.BEFORE_START, scheduled, holiday, absence, null, entry, false, future, null);
        }
        if (context.isLocked(day)) {
            var line = context.lines().get(day);
            if (nonNull(line)) {
                var trip = new Trip(line.getDriver(), line.getDirection(), line.getKm(), line.getDriver(), null, null);
                return planned(day, kindOf(trip), scheduled, holiday, absence, trip, entry, true, future, line.toTripCost());
            }
            var kind = isNull(entry) ? kindWithoutTrip(holiday, absence) : DayKind.SKIPPED;
            return planned(day, kind, scheduled, holiday, absence, null, entry, true, future, null);
        }

        Trip trip;
        DayKind kind;
        if (nonNull(entry)) {
            trip = entry.toTrip();
            kind = isNull(trip) ? DayKind.SKIPPED : kindOf(trip);
        } else if (nonNull(absence) || nonNull(holiday) || !scheduled) {
            trip = null;
            kind = kindWithoutTrip(holiday, absence);
        } else {
            trip = Trip.scheduled(rule.getDriver());
            kind = kindOf(trip);
        }
        var cost = isNull(trip) ? null : cost(day, trip, context);
        return planned(day, kind, scheduled, holiday, absence, trip, entry, false, future, cost);
    }

    private static TripCost cost(LocalDate day, Trip trip, Context context) {
        var book = context.priceBook();
        var vehicle = book.vehicleOf(trip.driver());
        var roundTripKm = book.roundTripKmOn(day);
        var km = nonNull(trip.km()) ? trip.km()
            : Direction.BOTH.equals(trip.direction()) ? roundTripKm : roundTripKm.divide(TWO, 1, RoundingMode.HALF_UP);
        var input = new TripCostInput(km, vehicle.litersPer100kmOn(day), book.fuelPriceOn(vehicle.fuelType(), day),
            book.tollRateOn(vehicle.tollProfile(), day).perPassOn(day), trip.passes(), trip.driver(), trip.tollPayer(),
            context.myShare(), trip.fuelAmount(), trip.tollAmount());
        return TripCostCalculator.calculate(input);
    }

    private static DayKind kindOf(Trip trip) {
        return Person.ME.equals(trip.driver()) ? DayKind.I_DRIVE : DayKind.COLLEAGUE_DRIVES;
    }

    private static DayKind kindWithoutTrip(@Nullable String holiday, @Nullable Absence absence) {
        if (nonNull(absence)) {
            return DayKind.ABSENCE;
        }
        return nonNull(holiday) ? DayKind.HOLIDAY : DayKind.NO_TRIP;
    }

    private static PlannedDay planned(LocalDate day, DayKind kind, boolean scheduled, @Nullable String holiday,
        @Nullable Absence absence, @Nullable Trip trip, @Nullable DayChoice entry, boolean locked, boolean future,
        @Nullable TripCost cost) {
        return new PlannedDay(day, kind, scheduled, holiday, isNull(absence) ? null : absence.getType(),
            isNull(absence) ? null : absence.getPerson(), trip, entry, locked, future, cost);
    }

    private record Context(
        LocalDate trackingStart,
        BigDecimal myShare,
        LocalDate today,
        PriceBook priceBook,
        List<ScheduleRule> rules,
        List<Absence> absences,
        Map<LocalDate, SettlementLine> lines,
        @Nullable LocalDate lockedUntil) {

        boolean isLocked(LocalDate day) {
            return nonNull(lockedUntil) && !day.isAfter(lockedUntil);
        }
    }
}
