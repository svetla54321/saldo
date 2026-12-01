package com.svetlecic.saldo.pricing.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class FuelPriceNotProposedException extends ApplicationException {

    public FuelPriceNotProposedException(long id) {
        super(HttpStatus.CONFLICT, "FUEL_PRICE_NOT_PROPOSED", "Fuel price %d is not a proposal".formatted(id));
    }
}
