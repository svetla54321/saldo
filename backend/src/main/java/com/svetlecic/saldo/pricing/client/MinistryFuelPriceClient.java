package com.svetlecic.saldo.pricing.client;

import static java.util.Objects.isNull;

import com.svetlecic.saldo.pricing.config.FuelPriceProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class MinistryFuelPriceClient {

    private final RestClient restClient;
    private final FuelPriceProperties fuelPriceProperties;

    public MinistryFuelData fetch() {
        var data = restClient.get()
            .uri(fuelPriceProperties.url())
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(MinistryFuelData.class);
        if (isNull(data)) {
            throw new RestClientException("Empty response from " + fuelPriceProperties.url());
        }
        return data;
    }
}
