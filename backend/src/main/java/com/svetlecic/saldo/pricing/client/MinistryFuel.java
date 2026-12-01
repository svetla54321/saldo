package com.svetlecic.saldo.pricing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MinistryFuel(
    long id,
    @JsonProperty("vrsta_goriva_id") @Nullable Long kindId) {

}
