package com.svetlecic.saldo.pricing.dto;

import com.svetlecic.saldo.common.domain.Person;
import com.svetlecic.saldo.pricing.domain.FuelType;
import com.svetlecic.saldo.pricing.domain.TollProfile;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A car used for the commute")
public record VehicleResponse(
    @Schema(description = "Vehicle id", example = "1")
    long id,
    @Schema(description = "Whose car it is")
    Person owner,
    @Schema(description = "Make and model", example = "Škoda Octavia 2.0 TDI")
    String name,
    @Schema(description = "Fuel")
    FuelType fuelType,
    @Schema(description = "ENC device discount model")
    TollProfile tollProfile,
    @Schema(description = "Consumption history, oldest first")
    List<ConsumptionResponse> consumptions) {

}
