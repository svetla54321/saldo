package com.svetlecic.saldo.pricing.service;

import com.svetlecic.saldo.pricing.config.FuelPriceProperties;
import com.svetlecic.saldo.pricing.domain.FuelPrice;
import com.svetlecic.saldo.pricing.domain.FuelPriceStatus;
import com.svetlecic.saldo.pricing.domain.FuelType;
import com.svetlecic.saldo.pricing.dto.FuelPriceRequest;
import com.svetlecic.saldo.pricing.dto.FuelPriceResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.pricing.exception.FuelPriceNotFoundException;
import com.svetlecic.saldo.pricing.exception.FuelPriceNotProposedException;
import com.svetlecic.saldo.pricing.exception.LastFuelPriceException;
import com.svetlecic.saldo.pricing.exception.PricingDataMissingException;
import com.svetlecic.saldo.pricing.mapper.PricingMapper;
import com.svetlecic.saldo.pricing.repository.FuelPriceRepository;
import com.svetlecic.saldo.pricing.validator.FuelPriceValidator;
import com.svetlecic.saldo.settings.service.SettingsService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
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
public class FuelPriceService {

    public static final FuelType COMMUTE_FUEL = FuelType.DIESEL;

    private static final BigDecimal SAME_PRICE_TOLERANCE = new BigDecimal("0.005");

    private final FuelPriceRepository fuelPriceRepository;
    private final PricingMapper pricingMapper;
    private final FuelPriceValidator fuelPriceValidator;
    private final SettingsService settingsService;
    private final FuelPriceProperties fuelPriceProperties;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<FuelPriceResponse> getFuelPrices() {

        return pricingMapper.toFuelPriceResponses(fuelPriceRepository.findAllByStatusInOrderByValidFromDescIdDesc(
            List.of(FuelPriceStatus.ACTIVE, FuelPriceStatus.PROPOSED)));
    }

    @Transactional(readOnly = true)
    public FuelPriceStateResponse getFuelPriceState() {

        return toState();
    }

    @Transactional
    public FuelPriceResponse addFuelPrice(@NonNull FuelPriceRequest request) {

        fuelPriceValidator.validate(request);
        var price = saveActive(FuelPrice.manual(request.fuelType(), request.validFrom(),
            request.price().setScale(3, RoundingMode.HALF_UP)));
        log.info("Set {} price from {}", request.fuelType().getCode(), request.validFrom());
        return pricingMapper.toFuelPriceResponse(price);
    }

    @Transactional
    public FuelPriceResponse accept(long id) {

        var proposal = findProposal(id);
        var existing = fuelPriceRepository.findByFuelTypeAndValidFromAndStatus(proposal.getFuelType(),
            proposal.getValidFrom(), FuelPriceStatus.ACTIVE);
        if (existing.isPresent()) {
            existing.get().replaceWith(proposal);
            fuelPriceRepository.delete(proposal);
            log.info("Accepted fuel price proposal {} into price {}", id, existing.get().getId());
            return pricingMapper.toFuelPriceResponse(existing.get());
        }
        proposal.accept();
        log.info("Accepted fuel price proposal {}", id);
        return pricingMapper.toFuelPriceResponse(proposal);
    }

    @Transactional
    public FuelPriceResponse reject(long id) {

        var proposal = findProposal(id);
        proposal.reject();
        log.info("Rejected fuel price proposal {}", id);
        return pricingMapper.toFuelPriceResponse(proposal);
    }

    @Transactional
    public void delete(long id) {

        var price = fuelPriceRepository.findById(id).orElseThrow(() -> new FuelPriceNotFoundException(id));
        if (price.isActive() && fuelPriceRepository.countByFuelTypeAndStatus(price.getFuelType(), FuelPriceStatus.ACTIVE) <= 1) {
            throw new LastFuelPriceException();
        }
        fuelPriceRepository.delete(price);
        log.info("Deleted fuel price {}", id);
    }

    @Transactional
    public FuelPriceStateResponse applyObservedPrice(@NonNull BigDecimal observed) {

        var now = clock.instant();
        var today = LocalDate.now(clock);
        var settings = settingsService.findSettings();
        settings.recordFuelCheck(now, false);
        fuelPriceRepository.deleteAll(fuelPriceRepository.findAllByFuelTypeAndStatus(COMMUTE_FUEL, FuelPriceStatus.PROPOSED));

        var current = findActiveOn(today).getPrice();
        if (isSamePrice(observed, current) || wasRejected(observed)) {
            return toState();
        }
        var change = observed.subtract(current).abs().divide(current, 4, RoundingMode.HALF_UP);
        if (settings.isFuelAutoApply() && change.compareTo(fuelPriceProperties.maxAutoChange()) <= 0) {
            saveActive(FuelPrice.fetched(COMMUTE_FUEL, today, observed, FuelPriceStatus.ACTIVE, now));
            log.info("Applied fetched {} price from {}", COMMUTE_FUEL.getCode(), today);
        } else {
            fuelPriceRepository.save(FuelPrice.fetched(COMMUTE_FUEL, today, observed, FuelPriceStatus.PROPOSED, now));
            log.info("Proposed fetched {} price from {}", COMMUTE_FUEL.getCode(), today);
        }
        fuelPriceRepository.flush();
        return toState();
    }

    @Transactional
    public FuelPriceStateResponse recordCheckFailure() {

        settingsService.recordFuelCheck(clock.instant(), true);
        return toState();
    }

    private FuelPriceStateResponse toState() {
        var settings = settingsService.findSettings();
        var proposal = fuelPriceRepository.findFirstByFuelTypeAndStatusOrderByIdDesc(COMMUTE_FUEL, FuelPriceStatus.PROPOSED)
            .orElse(null);
        return pricingMapper.toFuelPriceStateResponse(findActiveOn(LocalDate.now(clock)), proposal,
            settings.getLastFuelCheckAt(), settings.isLastFuelCheckFailed());
    }

    private FuelPrice findActiveOn(LocalDate day) {
        return fuelPriceRepository.findFirstByFuelTypeAndStatusAndValidFromLessThanEqualOrderByValidFromDesc(
                COMMUTE_FUEL, FuelPriceStatus.ACTIVE, day)
            .or(() -> fuelPriceRepository.findAllByStatusOrderByValidFromAsc(FuelPriceStatus.ACTIVE).stream()
                .filter(price -> COMMUTE_FUEL.equals(price.getFuelType()))
                .findFirst())
            .orElseThrow(() -> new PricingDataMissingException(COMMUTE_FUEL.getCode() + " price"));
    }

    private FuelPrice findProposal(long id) {
        var price = fuelPriceRepository.findById(id).orElseThrow(() -> new FuelPriceNotFoundException(id));
        if (!price.isProposed()) {
            throw new FuelPriceNotProposedException(id);
        }
        return price;
    }

    private FuelPrice saveActive(FuelPrice price) {
        return fuelPriceRepository.findByFuelTypeAndValidFromAndStatus(price.getFuelType(), price.getValidFrom(),
                FuelPriceStatus.ACTIVE)
            .map(existing -> {
                existing.replaceWith(price);
                return existing;
            })
            .orElseGet(() -> fuelPriceRepository.save(price));
    }

    private boolean wasRejected(BigDecimal observed) {
        return fuelPriceRepository.findFirstByFuelTypeAndStatusOrderByIdDesc(COMMUTE_FUEL, FuelPriceStatus.REJECTED)
            .filter(rejected -> isSamePrice(observed, rejected.getPrice()))
            .isPresent();
    }

    private static boolean isSamePrice(BigDecimal first, BigDecimal second) {
        return first.subtract(second).abs().compareTo(SAME_PRICE_TOLERANCE) < 0;
    }
}
