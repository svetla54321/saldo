package com.svetlecic.saldo.pricing.service;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

import com.svetlecic.saldo.pricing.domain.FuelPrice;
import com.svetlecic.saldo.pricing.domain.FuelPriceStatus;
import com.svetlecic.saldo.pricing.domain.PriceBook;
import com.svetlecic.saldo.pricing.domain.RouteDistance;
import com.svetlecic.saldo.pricing.domain.TollTariff;
import com.svetlecic.saldo.pricing.domain.Vehicle;
import com.svetlecic.saldo.pricing.domain.VehicleConsumption;
import com.svetlecic.saldo.pricing.domain.VehicleRates;
import com.svetlecic.saldo.pricing.dto.ConsumptionRequest;
import com.svetlecic.saldo.pricing.dto.RouteDistanceRequest;
import com.svetlecic.saldo.pricing.dto.RouteDistanceResponse;
import com.svetlecic.saldo.pricing.dto.TollTariffResponse;
import com.svetlecic.saldo.pricing.dto.VehicleResponse;
import com.svetlecic.saldo.pricing.exception.VehicleNotFoundException;
import com.svetlecic.saldo.pricing.mapper.PricingMapper;
import com.svetlecic.saldo.pricing.repository.FuelPriceRepository;
import com.svetlecic.saldo.pricing.repository.RouteDistanceRepository;
import com.svetlecic.saldo.pricing.repository.TollTariffRepository;
import com.svetlecic.saldo.pricing.repository.VehicleConsumptionRepository;
import com.svetlecic.saldo.pricing.repository.VehicleRepository;
import com.svetlecic.saldo.pricing.validator.ConsumptionValidator;
import com.svetlecic.saldo.pricing.validator.RouteDistanceValidator;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.Function;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingService {

    private final VehicleRepository vehicleRepository;
    private final VehicleConsumptionRepository vehicleConsumptionRepository;
    private final RouteDistanceRepository routeDistanceRepository;
    private final TollTariffRepository tollTariffRepository;
    private final FuelPriceRepository fuelPriceRepository;
    private final PricingMapper pricingMapper;
    private final ConsumptionValidator consumptionValidator;
    private final RouteDistanceValidator routeDistanceValidator;
    private final Clock clock;

    @Transactional(readOnly = true)
    public List<VehicleResponse> getVehicles() {

        var consumptions = findConsumptionsByVehicle();
        return vehicleRepository.findAllByOrderByIdAsc().stream()
            .map(vehicle -> pricingMapper.toVehicleResponse(vehicle, consumptions.getOrDefault(vehicle.getId(), List.of())))
            .toList();
    }

    @Transactional
    public VehicleResponse addConsumption(long vehicleId, @NonNull ConsumptionRequest request) {

        consumptionValidator.validate(request);
        var vehicle = vehicleRepository.findById(vehicleId).orElseThrow(() -> new VehicleNotFoundException(vehicleId));
        vehicleConsumptionRepository.findByVehicleIdAndValidFrom(vehicleId, request.validFrom())
            .ifPresentOrElse(consumption -> consumption.changeLitersPer100km(request.litersPer100km()),
                () -> vehicleConsumptionRepository.save(
                    new VehicleConsumption(vehicleId, request.validFrom(), request.litersPer100km())));
        log.info("Set consumption of vehicle {} from {}", vehicleId, request.validFrom());
        vehicleConsumptionRepository.flush();
        return pricingMapper.toVehicleResponse(vehicle, findConsumptionsByVehicle().getOrDefault(vehicleId, List.of()));
    }

    @Transactional(readOnly = true)
    public List<RouteDistanceResponse> getRouteDistances() {

        return pricingMapper.toRouteDistanceResponses(routeDistanceRepository.findAllByOrderByValidFromAsc());
    }

    @Transactional
    public RouteDistanceResponse addRouteDistance(@NonNull RouteDistanceRequest request) {

        routeDistanceValidator.validate(request);
        var routeDistance = routeDistanceRepository.findByValidFrom(request.validFrom())
            .map(existing -> {
                existing.changeRoundTripKm(request.roundTripKm());
                return existing;
            })
            .orElseGet(() -> routeDistanceRepository.save(new RouteDistance(request.validFrom(), request.roundTripKm())));
        log.info("Set round trip distance from {}", request.validFrom());
        return pricingMapper.toRouteDistanceResponse(routeDistance);
    }

    @Transactional(readOnly = true)
    public List<TollTariffResponse> getTollTariffs() {

        var today = LocalDate.now(clock);
        return tollTariffRepository.findAllByOrderByValidFromAsc().stream()
            .map(tariff -> pricingMapper.toTollTariffResponse(tariff, tariff.toRate().perPassOn(today)))
            .toList();
    }

    @Transactional(readOnly = true)
    public PriceBook loadPriceBook() {

        var consumptions = findConsumptionsByVehicle();
        var vehicles = vehicleRepository.findAllByOrderByIdAsc().stream()
            .collect(toMap(Vehicle::getOwner, vehicle -> new VehicleRates(vehicle.getName(), vehicle.getFuelType(),
                vehicle.getTollProfile(), byValidFrom(consumptions.getOrDefault(vehicle.getId(), List.of()),
                    VehicleConsumption::getValidFrom, VehicleConsumption::getLitersPer100km))));
        var fuelPrices = fuelPriceRepository.findAllByStatusOrderByValidFromAsc(FuelPriceStatus.ACTIVE).stream()
            .collect(groupingBy(FuelPrice::getFuelType)).entrySet().stream()
            .collect(toMap(Map.Entry::getKey,
                entry -> byValidFrom(entry.getValue(), FuelPrice::getValidFrom, FuelPrice::getPrice)));
        var tollRates = tollTariffRepository.findAllByOrderByValidFromAsc().stream()
            .collect(groupingBy(TollTariff::getProfile)).entrySet().stream()
            .collect(toMap(Map.Entry::getKey,
                entry -> byValidFrom(entry.getValue(), TollTariff::getValidFrom, TollTariff::toRate)));
        var roundTripKm = byValidFrom(routeDistanceRepository.findAllByOrderByValidFromAsc(),
            RouteDistance::getValidFrom, RouteDistance::getRoundTripKm);
        return new PriceBook(roundTripKm, vehicles, fuelPrices, tollRates);
    }

    private Map<Long, List<VehicleConsumption>> findConsumptionsByVehicle() {

        return vehicleConsumptionRepository.findAllByOrderByValidFromAsc().stream()
            .collect(groupingBy(VehicleConsumption::getVehicleId));
    }

    private static <T, V> NavigableMap<LocalDate, V> byValidFrom(List<T> items, Function<T, LocalDate> validFrom,
        Function<T, V> value) {
        TreeMap<LocalDate, V> values = items.stream().collect(toMap(validFrom, value, (first, second) -> second, TreeMap::new));
        return values;
    }
}
