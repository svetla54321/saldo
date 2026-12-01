package com.svetlecic.saldo.calendar.api;

import com.svetlecic.saldo.calendar.dto.DayEntryRequest;
import com.svetlecic.saldo.calendar.dto.DayResponse;
import com.svetlecic.saldo.calendar.service.CalendarService;
import com.svetlecic.saldo.common.exception.ProblemResponse;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Calendar")
@RestController
@RequiredArgsConstructor
class CalendarController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final CalendarService calendarService;

    @Operation(summary = "List days with their trips and costs")
    @ApiResponse(responseCode = "200", description = "One entry per day, both ends included")
    @ApiResponse(responseCode = "400", description = "Invalid range",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @GetMapping("/calendar")
    List<DayResponse> getCalendar(
        @Parameter(description = "First day", example = "2026-10-01")
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @Parameter(description = "Last day", example = "2026-10-31")
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        return calendarService.getCalendar(from, to);
    }

    @Operation(summary = "Save what happened on a day")
    @ApiResponse(responseCode = "200", description = "Day saved")
    @ApiResponse(responseCode = "400", description = "Invalid entry",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @ApiResponse(responseCode = "409", description = "Day is settled or before tracking starts",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PutMapping("/days/{day}")
    DayResponse saveDay(
        @Parameter(description = "Day", example = "2026-10-20")
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day,
        @Valid @RequestBody DayEntryRequest request) {

        return calendarService.saveDay(day, request);
    }

    @Operation(summary = "Return a day to the weekly schedule")
    @ApiResponse(responseCode = "200", description = "Day reset")
    @ApiResponse(responseCode = "409", description = "Day is settled or before tracking starts",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @DeleteMapping("/days/{day}")
    DayResponse resetDay(
        @Parameter(description = "Day", example = "2026-10-20")
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day) {

        return calendarService.resetDay(day);
    }

    @Operation(summary = "Calculate a day without saving it")
    @ApiResponse(responseCode = "200", description = "Calculated day")
    @ApiResponse(responseCode = "400", description = "Invalid entry",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping("/days/{day}/preview")
    DayResponse previewDay(
        @Parameter(description = "Day", example = "2026-10-20")
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate day,
        @Valid @RequestBody DayEntryRequest request) {

        return calendarService.previewDay(day, request);
    }
}
