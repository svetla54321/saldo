package com.svetlecic.saldo.pricing.mapper;

import com.svetlecic.saldo.pricing.domain.FuelPrice;
import com.svetlecic.saldo.pricing.domain.RouteDistance;
import com.svetlecic.saldo.pricing.domain.TollTariff;
import com.svetlecic.saldo.pricing.domain.Vehicle;
import com.svetlecic.saldo.pricing.domain.VehicleConsumption;
import com.svetlecic.saldo.pricing.dto.ConsumptionResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.pricing.dto.RouteDistanceResponse;
import com.svetlecic.saldo.pricing.dto.TollTariffResponse;
import com.svetlecic.saldo.pricing.dto.VehicleResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface PricingMapper {

    @Mapping(target = "id", source = "vehicle.id")
    @Mapping(target = "owner", source = "vehicle.owner")
    @Mapping(target = "name", source = "vehicle.name")
    @Mapping(target = "fuelType", source = "vehicle.fuelType")
    @Mapping(target = "tollProfile", source = "vehicle.tollProfile")
    @Mapping(target = "consumptions", source = "consumptions")
    VehicleResponse toVehicleResponse(Vehicle vehicle, List<VehicleConsumption> consumptions);

    ConsumptionResponse toConsumptionResponse(VehicleConsumption consumption);

    RouteDistanceResponse toRouteDistanceResponse(RouteDistance routeDistance);

    List<RouteDistanceResponse> toRouteDistanceResponses(List<RouteDistance> routeDistances);

    @Mapping(target = "profile", source = "tariff.profile")
    @Mapping(target = "validFrom", source = "tariff.validFrom")
    @Mapping(target = "baseOneWay", source = "tariff.baseOneWay")
    @Mapping(target = "discount", source = "tariff.discount")
    @Mapping(target = "seasonalDiscount", source = "tariff.seasonalDiscount")
    @Mapping(target = "perPassToday", source = "perPassToday")
    TollTariffResponse toTollTariffResponse(TollTariff tariff, BigDecimal perPassToday);

    FuelPriceResponse toFuelPriceResponse(FuelPrice fuelPrice);

    List<FuelPriceResponse> toFuelPriceResponses(List<FuelPrice> fuelPrices);

    @Mapping(target = "current", source = "current")
    @Mapping(target = "proposal", source = "proposal")
    @Mapping(target = "lastCheckAt", source = "lastCheckAt")
    @Mapping(target = "lastCheckFailed", source = "lastCheckFailed")
    FuelPriceStateResponse toFuelPriceStateResponse(FuelPrice current, @Nullable FuelPrice proposal,
        @Nullable Instant lastCheckAt, boolean lastCheckFailed);
}
