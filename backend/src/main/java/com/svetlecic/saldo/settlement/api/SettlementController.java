package com.svetlecic.saldo.settlement.api;

import com.svetlecic.saldo.common.exception.ProblemResponse;
import com.svetlecic.saldo.settlement.dto.SettlementPreviewResponse;
import com.svetlecic.saldo.settlement.dto.SettlementRequest;
import com.svetlecic.saldo.settlement.dto.SettlementResponse;
import com.svetlecic.saldo.settlement.service.SettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Settlements")
@RestController
@RequestMapping("/settlements")
@RequiredArgsConstructor
class SettlementController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final SettlementService settlementService;

    @Operation(summary = "List settlements, latest first")
    @ApiResponse(responseCode = "200", description = "Settlements")
    @GetMapping
    List<SettlementResponse> getSettlements() {

        return settlementService.getSettlements();
    }

    @Operation(summary = "Show what a settlement up to a day would cover")
    @ApiResponse(responseCode = "200", description = "Open trips and the amount due")
    @ApiResponse(responseCode = "409", description = "Day outside the open period",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @GetMapping("/preview")
    SettlementPreviewResponse previewSettlement(
        @Parameter(description = "Last day to settle", example = "2026-10-31")
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cutoff) {

        return settlementService.preview(cutoff);
    }

    @Operation(summary = "Record a payment and lock the settled days")
    @ApiResponse(responseCode = "201", description = "Settlement recorded")
    @ApiResponse(responseCode = "400", description = "Invalid payment",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Day outside the open period or nothing to settle",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SettlementResponse settle(@Valid @RequestBody SettlementRequest request) {

        return settlementService.settle(request);
    }

    @Operation(summary = "Undo the latest settlement and unlock its days")
    @ApiResponse(responseCode = "204", description = "Settlement undone")
    @ApiResponse(responseCode = "404", description = "No settlement",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @DeleteMapping("/latest")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void undoLatestSettlement() {

        settlementService.undoLast();
    }
}
