package com.svetlecic.saldo.overview.api;

import com.svetlecic.saldo.overview.dto.OverviewResponse;
import com.svetlecic.saldo.overview.service.OverviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Overview")
@RestController
@RequestMapping("/overview")
@RequiredArgsConstructor
class OverviewController {

    private final OverviewService overviewService;

    @Operation(summary = "Get the balance, today, projection and monthly totals")
    @ApiResponse(responseCode = "200", description = "Overview")
    @GetMapping
    OverviewResponse getOverview() {

        return overviewService.getOverview();
    }
}
