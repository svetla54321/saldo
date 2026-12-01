package com.svetlecic.saldo.pricing.exception;

import com.svetlecic.saldo.common.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class VehicleNotFoundException extends ApplicationException {

    public VehicleNotFoundException(long id) {
        super(HttpStatus.NOT_FOUND, "VEHICLE_NOT_FOUND", "Vehicle %d not found".formatted(id));
    }
}
