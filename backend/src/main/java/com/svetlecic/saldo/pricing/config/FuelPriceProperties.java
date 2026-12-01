package com.svetlecic.saldo.pricing.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("saldo.fuel-price")
public record FuelPriceProperties(
    @NotNull URI url,
    @NotBlank String location,
    @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal maxAutoChange,
    @NotBlank String cron,
    @NotNull Duration connectTimeout,
    @NotNull Duration readTimeout) {

}
