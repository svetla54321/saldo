package com.svetlecic.saldo.common.exception;

import static java.util.stream.Collectors.joining;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Comparator;
import java.util.List;

@Schema(description = "One invalid request field or parameter")
public record FieldViolation(
    @Schema(description = "Field or parameter name", example = "km")
    String field,
    @Schema(description = "Rule code", example = "KM_OUT_OF_RANGE")
    String code,
    @Schema(description = "Message", example = "must be between 0.1 and 500")
    String message) {

    public static final Comparator<FieldViolation> BY_FIELD_AND_CODE =
        Comparator.comparing(FieldViolation::field).thenComparing(FieldViolation::code);

    public static String describe(List<FieldViolation> violations) {
        return violations.stream()
            .map(violation -> violation.field() + ": " + violation.message())
            .collect(joining("; "));
    }

}
