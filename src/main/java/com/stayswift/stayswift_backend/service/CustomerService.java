package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.dto.CustomerRequest;
import com.stayswift.stayswift_backend.dto.CustomerResponse;
import com.stayswift.stayswift_backend.entity.Customer;
import com.stayswift.stayswift_backend.exception.ConflictException;
import com.stayswift.stayswift_backend.exception.ResourceNotFoundException;
import com.stayswift.stayswift_backend.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.stayswift.stayswift_backend.entity.User;
import com.stayswift.stayswift_backend.repository.UserRepository;


import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccessService accessService;
    private final UserRepository userRepository;

    public CustomerService(CustomerRepository customerRepository,
                           AccessService accessService,
                           UserRepository userRepository) {
        this.customerRepository = customerRepository;
        this.accessService = accessService;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAllByOrderByIdAsc()
                .stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        accessService.requireCustomerAccess(id);
        return CustomerResponse.from(findCustomer(id));
    }

    @Transactional
    public CustomerResponse registerCustomer(CustomerRequest request) {
        String email = normalizeEmail(request.email());

        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A customer with email " + email + " already exists");
        }

        Customer customer = new Customer(request.fullName().trim(), email, request.phone().trim());
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        accessService.requireCustomerAccess(id);
        Customer customer = findCustomer(id);
        String newEmail = normalizeEmail(request.email());

        // Only check for duplicates if the email is actually changing
        boolean emailChanged = !customer.getEmail().equals(newEmail);
        if (emailChanged && customerRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new ConflictException("A customer with email " + newEmail + " already exists");
        }

        customer.setFullName(request.fullName().trim());
        customer.setEmail(newEmail);
        customer.setPhone(request.phone().trim());

        // Send the UPDATE now so @PreUpdate sets updatedAt before we build the response
        customerRepository.flush();
        return CustomerResponse.from(customer);
    }

    // Will be used by BookingService in Step 7
    Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    // The customer profile of the logged-in user (404 if they don't have one yet)
    @Transactional(readOnly = true)
    public CustomerResponse getMyProfile() {
        Long userId = accessService.currentUserId();
        return customerRepository.findByUserId(userId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", userId));
    }

    // Creates the profile from the user's name and email, or returns the existing one
    @Transactional
    public CustomerResponse createMyProfile(String phone) {
        Long userId = accessService.currentUserId();

        var existing = customerRepository.findByUserId(userId);
        if (existing.isPresent()) {
            return CustomerResponse.from(existing.get());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        String email = normalizeEmail(user.getEmail());
        if (customerRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("A customer with email " + email + " already exists");
        }

        Customer customer = new Customer(user.getFullName().trim(), email, phone.trim());
        customer.setUser(user);
        return CustomerResponse.from(customerRepository.save(customer));
    }

    // "  Priya@Mail.COM " → "priya@mail.com"
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}