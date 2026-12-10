package com.stayswift.stayswift_backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

/** Optional body for check-out: room service, minibar, laundry, etc. */
public record CheckOutRequest(

        @DecimalMin(value = "0.00", message = "Extra charges cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Extra charges can have at most 2 decimals")
        BigDecimal extraCharges
) {
}