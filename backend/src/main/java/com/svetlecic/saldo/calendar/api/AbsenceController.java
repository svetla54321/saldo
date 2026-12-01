package com.svetlecic.saldo.calendar.api;

import com.svetlecic.saldo.calendar.dto.AbsenceRequest;
import com.svetlecic.saldo.calendar.dto.AbsenceResponse;
import com.svetlecic.saldo.calendar.service.AbsenceService;
import com.svetlecic.saldo.common.exception.ProblemResponse;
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

@Tag(name = "Absences")
@RestController
@RequestMapping("/absences")
@RequiredArgsConstructor
class AbsenceController {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final AbsenceService absenceService;

    @Operation(summary = "List absences, latest first")
    @ApiResponse(responseCode = "200", description = "Absences")
    @GetMapping
    List<AbsenceResponse> getAbsences() {

        return absenceService.getAbsences();
    }

    @Operation(summary = "Add an absence")
    @ApiResponse(responseCode = "201", description = "Absence added")
    @ApiResponse(responseCode = "400", description = "Invalid absence",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AbsenceResponse createAbsence(@Valid @RequestBody AbsenceRequest request) {

        return absenceService.create(request);
    }

    @Operation(summary = "Delete an absence")
    @ApiResponse(responseCode = "204", description = "Absence deleted")
    @ApiResponse(responseCode = "404", description = "Absence not found",
        content = @Content(mediaType = PROBLEM_JSON, schema = @Schema(implementation = ProblemResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteAbsence(
        @Parameter(description = "Absence id", example = "5") @PathVariable long id) {

        absenceService.delete(id);
    }
}
