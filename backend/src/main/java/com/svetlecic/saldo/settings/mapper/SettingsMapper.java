package com.svetlecic.saldo.settings.mapper;

import com.svetlecic.saldo.settings.domain.AppSettings;
import com.svetlecic.saldo.settings.dto.SettingsResponse;
import org.mapstruct.Mapper;

@Mapper
public interface SettingsMapper {

    SettingsResponse toSettingsResponse(AppSettings settings, boolean openingStateEditable);
}
