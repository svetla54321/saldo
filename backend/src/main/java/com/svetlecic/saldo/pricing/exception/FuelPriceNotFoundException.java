package com.svetlecic.saldo.pricing.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class FuelPriceNotFoundException extends ApplicationException {

    public FuelPriceNotFoundException(long id) {
        super(HttpStatus.NOT_FOUND, "FUEL_PRICE_NOT_FOUND", "Fuel price %d not found".formatted(id));
    }
}
