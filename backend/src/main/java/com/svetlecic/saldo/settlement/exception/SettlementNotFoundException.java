package com.svetlecic.saldo.settlement.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class SettlementNotFoundException extends ApplicationException {

    public SettlementNotFoundException() {
        super(HttpStatus.NOT_FOUND, "SETTLEMENT_NOT_FOUND", "There is no settlement to undo");
    }
}
