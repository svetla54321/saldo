package com.svetlecic.saldo.pricing.api;

import com.svetlecic.saldo.common.exception.ProblemResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceRequest;
import com.svetlecic.saldo.pricing.dto.FuelPriceResponse;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.pricing.service.FuelPriceChecker;
import com.svetlecic.saldo.pricing.service.FuelPriceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Fuel prices")
@RestController
@RequestMapping("/fuel-prices")
@RequiredArgsConstructor
class FuelPriceController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final FuelPriceService fuelPriceService;
    private final FuelPriceChecker fuelPriceChecker;

    @Operation(summary = "List active prices and proposals, newest first")
    @ApiResponse(responseCode = "200", description = "Prices")
    @GetMapping
    List<FuelPriceResponse> getFuelPrices() {

        return fuelPriceService.getFuelPrices();
    }

    @Operation(summary = "Get today's diesel price and the open proposal")
    @ApiResponse(responseCode = "200", description = "Price state")
    @GetMapping("/state")
    FuelPriceStateResponse getFuelPriceState() {

        return fuelPriceService.getFuelPriceState();
    }

    @Operation(summary = "Set a price from a day")
    @ApiResponse(responseCode = "200", description = "Price saved")
    @ApiResponse(responseCode = "400", description = "Invalid price",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping
    FuelPriceResponse addFuelPrice(@Valid @RequestBody FuelPriceRequest request) {

        return fuelPriceService.addFuelPrice(request);
    }

    @Operation(summary = "Fetch today's price from the Ministry of Economy")
    @ApiResponse(responseCode = "200", description = "Price state after the check")
    @PostMapping("/check")
    FuelPriceStateResponse checkFuelPrice() {

        return fuelPriceChecker.check();
    }

    @Operation(summary = "Accept a proposed price")
    @ApiResponse(responseCode = "200", description = "Price accepted")
    @ApiResponse(responseCode = "404", description = "Price not found",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Not a proposal",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping("/{id}/accept")
    FuelPriceResponse acceptFuelPrice(
        @Parameter(description = "Price id", example = "4") @PathVariable long id) {

        return fuelPriceService.accept(id);
    }

    @Operation(summary = "Reject a proposed price")
    @ApiResponse(responseCode = "200", description = "Price rejected")
    @ApiResponse(responseCode = "404", description = "Price not found",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Not a proposal",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping("/{id}/reject")
    FuelPriceResponse rejectFuelPrice(
        @Parameter(description = "Price id", example = "4") @PathVariable long id) {

        return fuelPriceService.reject(id);
    }

    @Operation(summary = "Delete a price")
    @ApiResponse(responseCode = "204", description = "Price deleted")
    @ApiResponse(responseCode = "404", description = "Price not found",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Last active price",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteFuelPrice(
        @Parameter(description = "Price id", example = "4") @PathVariable long id) {

        fuelPriceService.delete(id);
    }
}
