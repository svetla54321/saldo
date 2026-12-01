package com.svetlecic.saldo.pricing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MinistryPrice(
    @JsonProperty("gorivo_id") long fuelId,
    @JsonProperty("cijena") @Nullable BigDecimal price) {

}
