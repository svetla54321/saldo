package com.svetlecic.saldo.pricing.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class PricingDataMissingException extends ApplicationException {

    public PricingDataMissingException(String what) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "PRICING_DATA_MISSING", "No %s is configured".formatted(what));
    }
}
