package com.svetlecic.saldo.settlement.service;

import static java.util.stream.Collectors.toMap;

import com.svetlecic.saldo.calendar.domain.PlannedDay;
import com.svetlecic.saldo.calendar.service.DayPlanner;
import com.svetlecic.saldo.cost.helper.TripCostCalculator;
import com.svetlecic.saldo.settings.service.SettingsService;
import com.svetlecic.saldo.settlement.domain.OpenPeriod;
import com.svetlecic.saldo.settlement.domain.Settlement;
import com.svetlecic.saldo.settlement.domain.SettlementLine;
import com.svetlecic.saldo.settlement.dto.SettlementPreviewResponse;
import com.svetlecic.saldo.settlement.dto.SettlementRequest;
import com.svetlecic.saldo.settlement.dto.SettlementResponse;
import com.svetlecic.saldo.settlement.exception.CutoffOutOfRangeException;
import com.svetlecic.saldo.settlement.exception.NothingToSettleException;
import com.svetlecic.saldo.settlement.exception.SettlementNotFoundException;
import com.svetlecic.saldo.settlement.mapper.SettlementMapper;
import com.svetlecic.saldo.settlement.repository.SettlementLineCount;
import com.svetlecic.saldo.settlement.repository.SettlementLineRepository;
import com.svetlecic.saldo.settlement.repository.SettlementRepository;
import com.svetlecic.saldo.settlement.validator.SettlementValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final SettlementLineRepository settlementLineRepository;
    private final SettingsService settingsService;
    private final DayPlanner dayPlanner;
    private final SettlementMapper settlementMapper;
    private final SettlementValidator settlementValidator;

    @Transactional(readOnly = true)
    public List<SettlementResponse> getSettlements() {

        var counts = settlementLineRepository.countBySettlement().stream()
            .collect(toMap(SettlementLineCount::settlementId, SettlementLineCount::lineCount));
        return settlementRepository.findAllByOrderByCutoffDateDesc().stream()
            .map(settlement -> settlementMapper.toSettlementResponse(settlement,
                counts.getOrDefault(settlement.getId(), 0L)))
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<SettlementResponse> findLastSettlement() {

        return getSettlements().stream().findFirst();
    }

    @Transactional(readOnly = true)
    public OpenPeriod getOpenPeriod() {

        return openPeriod(dayPlanner.today());
    }

    @Transactional(readOnly = true)
    public SettlementPreviewResponse preview(@NonNull LocalDate cutoff) {

        var period = openPeriod(cutoff);
        ensureCutoffInRange(cutoff, period);
        return settlementMapper.toSettlementPreviewResponse(period);
    }

    @Transactional
    public SettlementResponse settle(@NonNull SettlementRequest request) {

        settlementValidator.validate(request);
        var period = openPeriod(request.cutoffDate());
        ensureCutoffInRange(request.cutoffDate(), period);
        if (period.isEmpty()) {
            throw new NothingToSettleException(request.cutoffDate());
        }
        var settlement = settlementRepository.save(new Settlement(request.cutoffDate(), period.balance(),
            request.amountPaid(), request.paidOn(), request.note()));
        settlementLineRepository.saveAll(period.trips().stream()
            .map(day -> new SettlementLine(settlement.getId(), day.day(), day.trip().driver(), day.trip().direction(),
                day.cost()))
            .toList());
        log.info("Settled {} trips up to {} with settlement {}", period.trips().size(), request.cutoffDate(),
            settlement.getId());
        return settlementMapper.toSettlementResponse(settlement, period.trips().size());
    }

    @Transactional
    public void undoLast() {

        var last = settlementRepository.findFirstByOrderByCutoffDateDesc().orElseThrow(SettlementNotFoundException::new);
        settlementRepository.deleteByIdReturningCount(last.getId());
        log.info("Undid settlement {} up to {}", last.getId(), last.getCutoffDate());
    }

    private OpenPeriod openPeriod(LocalDate until) {
        var settings = settingsService.findSettings();
        var last = settlementRepository.findFirstByOrderByCutoffDateDesc();
        var from = last.map(settlement -> settlement.getCutoffDate().plusDays(1)).orElse(settings.getTrackingStart());
        var carryIn = last.map(Settlement::getCarryOver).orElse(settings.getOpeningBalance());
        var trips = until.isBefore(from)
            ? List.<PlannedDay>of()
            : dayPlanner.plan(from, until).stream().filter(PlannedDay::hasCost).toList();
        var balance = trips.stream()
            .map(day -> day.cost().myNet())
            .reduce(carryIn, BigDecimal::add);
        return new OpenPeriod(from, until, carryIn, trips, TripCostCalculator.money(balance));
    }

    private void ensureCutoffInRange(LocalDate cutoff, OpenPeriod period) {
        var today = dayPlanner.today();
        if (cutoff.isBefore(period.from()) || cutoff.isAfter(today)) {
            throw new CutoffOutOfRangeException(cutoff, period.from(), today);
        }
    }
}
