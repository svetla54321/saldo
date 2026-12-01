package com.svetlecic.saldo.pricing.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class LastFuelPriceException extends ApplicationException {

    public LastFuelPriceException() {
        super(HttpStatus.CONFLICT, "LAST_FUEL_PRICE", "The only active fuel price cannot be deleted");
    }
}
