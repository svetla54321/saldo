package com.svetlecic.saldo.pricing.config;

import java.net.http.HttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
class FuelPriceClientConfig {

    @Bean
    RestClient restClient(RestClient.Builder builder, FuelPriceProperties fuelPriceProperties) {
        var httpClient = HttpClient.newBuilder()
            .connectTimeout(fuelPriceProperties.connectTimeout())
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(fuelPriceProperties.readTimeout());
        return builder.requestFactory(requestFactory).build();
    }
}
