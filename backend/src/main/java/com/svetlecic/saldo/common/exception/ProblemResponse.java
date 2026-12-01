package com.svetlecic.saldo.common.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(name = "Problem", description = "Error response (RFC 9457)")
public record ProblemResponse(
    @Schema(example = "about:blank")
    String type,
    @Schema(example = "Conflict")
    String title,
    @Schema(example = "409")
    int status,
    @Schema(example = "Day 2026-10-13 is locked by a settlement")
    String detail,
    @Schema(example = "/api/v1/days/2026-10-13")
    String instance,
    @Schema(description = "Error code, missing on 5xx", example = "DAY_LOCKED",
        nullable = true)
    String code,
    @Schema(description = "Same as the X-Request-Id header")
    String requestId,
    @Schema(description = "Invalid fields")
    List<FieldViolation> errors) {

}
