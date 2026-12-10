package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.dto.RegisterRequest;
import com.stayswift.stayswift_backend.dto.UserResponse;
import com.stayswift.stayswift_backend.entity.Role;
import com.stayswift.stayswift_backend.entity.User;
import com.stayswift.stayswift_backend.exception.ConflictException;
import com.stayswift.stayswift_backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.stayswift.stayswift_backend.dto.LoginRequest;
import com.stayswift.stayswift_backend.dto.LoginResponse;
import com.stayswift.stayswift_backend.exception.UnauthorizedException;
import com.stayswift.stayswift_backend.dto.CreateUserRequest;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.CUSTOMER);   // public sign-up is always CUSTOMER

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role());   // admin chooses the role

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Same message for "no such email" and "wrong password", so attackers can't discover which emails exist
        User user = userRepository.findByEmailIgnoreCase(email)
                .filter(User::isActive)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        String token = jwtService.generateToken(user);
        return new LoginResponse(token, "Bearer", jwtService.getExpirySeconds(), UserResponse.from(user));
    }
}