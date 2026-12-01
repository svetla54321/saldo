package com.svetlecic.saldo.pricing.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import org.jspecify.annotations.Nullable;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MinistryStation(
    long id,
    @JsonProperty("mjesto") @Nullable String place,
    @JsonProperty("cjenici") @Nullable List<MinistryPrice> prices) {

}
