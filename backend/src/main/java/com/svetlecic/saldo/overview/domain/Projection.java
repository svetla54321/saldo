package com.svetlecic.saldo.overview.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Projection(
    BigDecimal amount,
    long trips,
    LocalDate until) {

}
