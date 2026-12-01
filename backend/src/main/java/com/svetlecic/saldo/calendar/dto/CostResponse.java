package com.svetlecic.saldo.calendar.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Cost of one day's trip")
public record CostResponse(
    @Schema(description = "Kilometers driven", example = "75.0")
    BigDecimal km,
    @Schema(description = "Liters used", example = "2.85")
    BigDecimal liters,
    @Schema(description = "Fuel price per liter", example = "1.84")
    BigDecimal fuelPrice,
    @Schema(description = "Fuel cost", example = "5.244")
    BigDecimal fuel,
    @Schema(description = "ENC charge per pass", example = "1.33")
    BigDecimal tollPerPass,
    @Schema(description = "Toll passes", example = "2")
    int passes,
    @Schema(description = "Toll cost", example = "2.66")
    BigDecimal toll,
    @Schema(description = "Fuel and toll together", example = "7.904")
    BigDecimal total,
    @Schema(description = "My part of the total", example = "3.952")
    BigDecimal myShare,
    @Schema(description = "What I paid myself", example = "0")
    BigDecimal paidByMe,
    @Schema(description = "Change of my balance, positive when I owe", example = "3.952")
    BigDecimal myNet) {

}
