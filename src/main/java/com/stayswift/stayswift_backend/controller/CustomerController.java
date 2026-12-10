package com.stayswift.stayswift_backend.controller;

import com.stayswift.stayswift_backend.dto.CustomerRequest;
import com.stayswift.stayswift_backend.dto.CustomerResponse;
import com.stayswift.stayswift_backend.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.stayswift.stayswift_backend.dto.PhoneRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET /api/customers   (later: admin only)
    @GetMapping
    public List<CustomerResponse> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // GET /api/customers/me   (the logged-in user's own profile)
    @GetMapping("/me")
    public CustomerResponse getMyProfile() {
        return customerService.getMyProfile();
    }

    // POST /api/customers/me   body: { "phone": "9876543210" }
    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse createMyProfile(@Valid @RequestBody PhoneRequest request) {
        return customerService.createMyProfile(request.phone());
    }

    // GET /api/customers/1
    @GetMapping("/{id}")
    public CustomerResponse getCustomer(@PathVariable("id") Long id) {
        return customerService.getCustomer(id);
    }

    // POST /api/customers   (register)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse registerCustomer(@Valid @RequestBody CustomerRequest request) {
        return customerService.registerCustomer(request);
    }

    // PUT /api/customers/1   (update profile)
    @PutMapping("/{id}")
    public CustomerResponse updateCustomer(@PathVariable("id") Long id,
                                           @Valid @RequestBody CustomerRequest request) {
        return customerService.updateCustomer(id, request);
    }
}