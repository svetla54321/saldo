package com.svetlecic.saldo.calendar.api;

import com.svetlecic.saldo.calendar.dto.HolidayResponse;
import com.svetlecic.saldo.calendar.service.CalendarService;
import com.svetlecic.saldo.common.exception.ProblemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Holidays")
@RestController
@RequestMapping("/holidays")
@RequiredArgsConstructor
class HolidayController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final CalendarService calendarService;

    @Operation(summary = "List Croatian public holidays of a year")
    @ApiResponse(responseCode = "200", description = "Holidays in date order")
    @ApiResponse(responseCode = "400", description = "Invalid year",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @GetMapping
    List<HolidayResponse> getHolidays(
        @Parameter(description = "Year", example = "2027") @RequestParam @Min(2000) @Max(2100) int year) {

        return calendarService.getHolidays(year);
    }
}
