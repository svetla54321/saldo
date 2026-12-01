package com.svetlecic.saldo.pricing.api;

import com.svetlecic.saldo.common.exception.ProblemResponse;
import com.svetlecic.saldo.pricing.dto.RouteDistanceRequest;
import com.svetlecic.saldo.pricing.dto.RouteDistanceResponse;
import com.svetlecic.saldo.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Route")
@RestController
@RequestMapping("/route-distances")
@RequiredArgsConstructor
class RouteDistanceController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final PricingService pricingService;

    @Operation(summary = "List round trip distances, oldest first")
    @ApiResponse(responseCode = "200", description = "Distances")
    @GetMapping
    List<RouteDistanceResponse> getRouteDistances() {

        return pricingService.getRouteDistances();
    }

    @Operation(summary = "Set the round trip distance from a day")
    @ApiResponse(responseCode = "200", description = "Distance saved")
    @ApiResponse(responseCode = "400", description = "Invalid distance",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping
    RouteDistanceResponse addRouteDistance(@Valid @RequestBody RouteDistanceRequest request) {

        return pricingService.addRouteDistance(request);
    }
}
