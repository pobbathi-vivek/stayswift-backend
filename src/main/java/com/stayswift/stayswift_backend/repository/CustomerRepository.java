package com.stayswift.stayswift_backend.repository;

import com.stayswift.stayswift_backend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Is this email already registered? (Priya@Mail.com and priya@mail.com count as the same)
    boolean existsByEmailIgnoreCase(String email);

    List<Customer> findAllByOrderByIdAsc();
    Optional<Customer> findByUserId(Long userId);
}