package com.svetlecic.saldo.pricing.service;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import com.svetlecic.saldo.pricing.client.MinistryFuelPriceClient;
import com.svetlecic.saldo.pricing.config.FuelPriceProperties;
import com.svetlecic.saldo.pricing.dto.FuelPriceStateResponse;
import com.svetlecic.saldo.pricing.helper.MinistryPriceSelector;
import com.svetlecic.saldo.settings.service.SettingsService;
import java.time.Clock;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
@RequiredArgsConstructor
public class FuelPriceChecker {

    private final MinistryFuelPriceClient ministryFuelPriceClient;
    private final FuelPriceService fuelPriceService;
    private final FuelPriceProperties fuelPriceProperties;
    private final SettingsService settingsService;
    private final TaskScheduler taskScheduler;
    private final Clock clock;

    @Scheduled(cron = "${saldo.fuel-price.cron}", zone = "Europe/Zagreb")
    void checkOnSchedule() {
        check();
    }

    @EventListener(ApplicationReadyEvent.class)
    void checkIfMissed() {
        var lastCheck = settingsService.findSettings().getLastFuelCheckAt();
        var now = ZonedDateTime.now(clock);
        var due = isNull(lastCheck)
            ? now
            : CronExpression.parse(fuelPriceProperties.cron()).next(lastCheck.atZone(clock.getZone()));
        if (nonNull(due) && !due.isAfter(now)) {
            log.info("Scheduled fuel price check was missed, running it now");
            taskScheduler.schedule(this::check, clock.instant());
        }
    }

    public FuelPriceStateResponse check() {

        try {
            var observed = MinistryPriceSelector.dieselPrice(ministryFuelPriceClient.fetch(), fuelPriceProperties.location());
            if (observed.isEmpty()) {
                log.warn("Fuel price check found no diesel prices");
                return fuelPriceService.recordCheckFailure();
            }
            return fuelPriceService.applyObservedPrice(observed.get());
        } catch (RestClientException exception) {
            log.warn("Fuel price check failed: {}", exception.getMessage());
            return fuelPriceService.recordCheckFailure();
        }
    }
}
