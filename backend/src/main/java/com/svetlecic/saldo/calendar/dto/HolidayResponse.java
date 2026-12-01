package com.svetlecic.saldo.calendar.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

@Schema(description = "A public holiday in Croatia")
public record HolidayResponse(
    @Schema(description = "Day", example = "2027-05-27")
    LocalDate day,
    @Schema(description = "Name", example = "Tijelovo")
    String name) {

}
