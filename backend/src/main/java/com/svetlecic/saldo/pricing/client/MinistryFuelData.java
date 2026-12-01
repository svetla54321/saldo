package com.svetlecic.saldo.pricing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MinistryFuelData(
    @JsonProperty("postajas") @Nullable List<MinistryStation> stations,
    @JsonProperty("gorivos") @Nullable List<MinistryFuel> fuels) {

}
