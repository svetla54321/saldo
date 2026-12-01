package com.svetlecic.saldo.pricing.api;

import com.svetlecic.saldo.pricing.dto.TollTariffResponse;
import com.svetlecic.saldo.pricing.service.PricingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tolls")
@RestController
@RequestMapping("/toll-tariffs")
@RequiredArgsConstructor
class TollTariffController {

    private final PricingService pricingService;

    @Operation(summary = "List ENC tariffs")
    @ApiResponse(responseCode = "200", description = "Tariffs")
    @GetMapping
    List<TollTariffResponse> getTollTariffs() {

        return pricingService.getTollTariffs();
    }
}
