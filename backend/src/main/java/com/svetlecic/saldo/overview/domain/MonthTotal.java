package com.svetlecic.saldo.overview.domain;

import java.math.BigDecimal;

public record MonthTotal(
    int year,
    int month,
    BigDecimal done,
    BigDecimal projected,
    BigDecimal total,
    long trips) {

}
