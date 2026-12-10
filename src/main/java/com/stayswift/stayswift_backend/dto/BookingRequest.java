package com.stayswift.stayswift_backend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BookingRequest(

        @NotNull(message = "Room id is required")
        Long roomId,

        // Step 9: this will come from the logged-in user instead of the request
        @NotNull(message = "Customer id is required")
        Long customerId,

        @NotNull(message = "Check-in date is required")
        @FutureOrPresent(message = "Check-in date cannot be in the past")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate,

        @NotNull(message = "Number of guests is required")
        @Min(value = 1, message = "At least 1 guest is required")
        @Max(value = 10, message = "At most 10 guests are allowed")
        Integer numberOfGuests
) {
}