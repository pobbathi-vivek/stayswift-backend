package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Customer;

import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getFullName(),
                c.getEmail(),
                c.getPhone(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}