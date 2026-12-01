package com.svetlecic.saldo.settings.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class SettingsMissingException extends ApplicationException {

    public SettingsMissingException() {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "SETTINGS_MISSING", "The settings row is missing");
    }
}
