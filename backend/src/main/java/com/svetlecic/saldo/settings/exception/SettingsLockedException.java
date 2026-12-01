package com.svetlecic.saldo.settings.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class SettingsLockedException extends ApplicationException {

    public SettingsLockedException() {
        super(HttpStatus.CONFLICT, "OPENING_STATE_LOCKED",
            "Tracking start and opening balance cannot change after the first settlement");
    }
}
