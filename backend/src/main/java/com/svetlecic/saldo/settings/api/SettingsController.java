package com.svetlecic.saldo.settings.api;

import com.svetlecic.saldo.common.exception.ProblemResponse;
import com.svetlecic.saldo.settings.dto.SettingsRequest;
import com.svetlecic.saldo.settings.dto.SettingsResponse;
import com.svetlecic.saldo.settings.service.SettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Settings")
@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
class SettingsController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final SettingsService settingsService;

    @Operation(summary = "Get the settings")
    @ApiResponse(responseCode = "200", description = "Settings")
    @GetMapping
    SettingsResponse getSettings() {

        return settingsService.getSettings();
    }

    @Operation(summary = "Save the settings")
    @ApiResponse(responseCode = "200", description = "Settings saved")
    @ApiResponse(responseCode = "400", description = "Invalid settings",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Start or opening balance locked by a settlement",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PutMapping
    SettingsResponse updateSettings(@Valid @RequestBody SettingsRequest request) {

        return settingsService.update(request);
    }
}
