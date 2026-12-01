package com.svetlecic.saldo.settings.service;

import com.svetlecic.saldo.settings.domain.AppSettings;
import com.svetlecic.saldo.settings.dto.SettingsRequest;
import com.svetlecic.saldo.settings.dto.SettingsResponse;
import com.svetlecic.saldo.settings.exception.SettingsLockedException;
import com.svetlecic.saldo.settings.exception.SettingsMissingException;
import com.svetlecic.saldo.settings.mapper.SettingsMapper;
import com.svetlecic.saldo.settings.repository.AppSettingsRepository;
import com.svetlecic.saldo.settings.validator.SettingsValidator;
import com.svetlecic.saldo.settlement.repository.SettlementRepository;
import java.time.Instant;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsService {

    private final AppSettingsRepository appSettingsRepository;
    private final SettlementRepository settlementRepository;
    private final SettingsMapper settingsMapper;
    private final SettingsValidator settingsValidator;

    @Transactional(readOnly = true)
    public SettingsResponse getSettings() {

        return settingsMapper.toSettingsResponse(findSettings(), settlementRepository.count() == 0);
    }

    @Transactional
    public SettingsResponse update(@NonNull SettingsRequest request) {

        settingsValidator.validate(request);
        var settings = findSettings();
        var editable = settlementRepository.count() == 0;
        if (!editable && settings.changesOpeningState(request.trackingStart(), request.openingBalance())) {
            throw new SettingsLockedException();
        }
        settings.update(request.trackingStart(), request.openingBalance(), request.myShare(), request.fuelAutoApply());
        log.info("Updated settings, tracking from {}", request.trackingStart());
        return settingsMapper.toSettingsResponse(settings, editable);
    }

    @Transactional
    public void recordFuelCheck(@NonNull Instant checkedAt, boolean failed) {

        findSettings().recordFuelCheck(checkedAt, failed);
    }

    public AppSettings findSettings() {

        return appSettingsRepository.findFirstByOrderByIdAsc().orElseThrow(SettingsMissingException::new);
    }
}
