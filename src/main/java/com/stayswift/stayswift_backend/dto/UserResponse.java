package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Role;
import com.stayswift.stayswift_backend.entity.User;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}