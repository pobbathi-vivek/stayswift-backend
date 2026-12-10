package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RoomRequest(

        @NotBlank(message = "Room number is required")
        @Size(max = 20, message = "Room number can be at most 20 characters")
        String roomNumber,

        @NotNull(message = "Room type is required (SINGLE, DOUBLE, DELUXE or SUITE)")
        RoomType type,

        @NotNull(message = "Price per night is required")
        @DecimalMin(value = "1.00", message = "Price per night must be at least 1.00")
        @Digits(integer = 8, fraction = 2, message = "Price can have at most 8 digits and 2 decimals")
        BigDecimal pricePerNight,

        @NotNull(message = "Capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        @Max(value = 10, message = "Capacity can be at most 10")
        Integer capacity,

        @Size(max = 500, message = "Description can be at most 500 characters")
        String description,

        Boolean active
) {
}