package com.stayswift.stayswift_backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelRequest(

        @NotBlank(message = "Hotel name is required")
        @Size(max = 150, message = "Hotel name can be at most 150 characters")
        String name,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City can be at most 100 characters")
        String city,

        @NotBlank(message = "Address is required")
        @Size(max = 300, message = "Address can be at most 300 characters")
        String address,

        @Size(max = 1000, message = "Description can be at most 1000 characters")
        String description,

        // optional, but if given must be 1-5
        @Min(value = 1, message = "Star rating must be between 1 and 5")
        @Max(value = 5, message = "Star rating must be between 1 and 5")
        Integer starRating
) {
}