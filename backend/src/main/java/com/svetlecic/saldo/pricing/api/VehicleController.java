package com.svetlecic.saldo.pricing.api;

import com.svetlecic.saldo.common.exception.ProblemResponse;
import com.svetlecic.saldo.pricing.dto.ConsumptionRequest;
import com.svetlecic.saldo.pricing.dto.VehicleResponse;
import com.svetlecic.saldo.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Vehicles")
@RestController
@RequestMapping("/vehicles")
@RequiredArgsConstructor
class VehicleController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final PricingService pricingService;

    @Operation(summary = "List both cars with their consumption history")
    @ApiResponse(responseCode = "200", description = "Cars")
    @GetMapping
    List<VehicleResponse> getVehicles() {

        return pricingService.getVehicles();
    }

    @Operation(summary = "Set a car's consumption from a day")
    @ApiResponse(responseCode = "200", description = "Consumption saved")
    @ApiResponse(responseCode = "400", description = "Invalid consumption",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "404", description = "Car not found",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping("/{id}/consumptions")
    VehicleResponse addConsumption(
        @Parameter(description = "Vehicle id", example = "1") @PathVariable long id,
        @Valid @RequestBody ConsumptionRequest request) {

        return pricingService.addConsumption(id, request);
    }
}
