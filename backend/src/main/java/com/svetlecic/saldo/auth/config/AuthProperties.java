package com.svetlecic.saldo.auth.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("saldo.auth")
public record AuthProperties(
    @NotBlank String username,
    @NotBlank String passwordHash,
    @NotBlank @Size(min = 32) String rememberMeKey,
    @NotNull Duration rememberMeValidity) {

}
