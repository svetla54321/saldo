package com.svetlecic.saldo.calendar.api;

import com.svetlecic.saldo.calendar.dto.ScheduleRuleRequest;
import com.svetlecic.saldo.calendar.dto.ScheduleRuleResponse;
import com.svetlecic.saldo.calendar.service.ScheduleService;
import com.svetlecic.saldo.common.exception.ProblemResponse;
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

@Tag(name = "Schedule")
@RestController
@RequestMapping("/schedule-rules")
@RequiredArgsConstructor
class ScheduleController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final ScheduleService scheduleService;

    @Operation(summary = "List weekly schedules, oldest first")
    @ApiResponse(responseCode = "200", description = "Schedules")
    @GetMapping
    List<ScheduleRuleResponse> getScheduleRules() {

        return scheduleService.getScheduleRules();
    }

    @Operation(summary = "Use a new weekly schedule from a day")
    @ApiResponse(responseCode = "200", description = "Schedule saved")
    @ApiResponse(responseCode = "400", description = "Invalid schedule",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Starts before the current schedule",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping
    ScheduleRuleResponse addScheduleRule(@Valid @RequestBody ScheduleRuleRequest request) {

        return scheduleService.addScheduleRule(request);
    }
}
