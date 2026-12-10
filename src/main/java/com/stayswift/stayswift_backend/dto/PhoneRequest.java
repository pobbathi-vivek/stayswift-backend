package com.stayswift.stayswift_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PhoneRequest(

        @NotBlank(message = "Phone is required")
        @Pattern(regexp = "^\\+?[0-9]{10,14}$",
                message = "Phone must be 10 to 14 digits, optionally starting with +")
        String phone
) {
}