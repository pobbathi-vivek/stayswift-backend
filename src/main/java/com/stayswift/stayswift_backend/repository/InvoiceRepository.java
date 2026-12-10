package com.stayswift.stayswift_backend.repository;

import com.stayswift.stayswift_backend.entity.Invoice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // Load the invoice with its booking, room, hotel and customer in one query
    @EntityGraph(attributePaths = {"booking", "booking.room", "booking.room.hotel", "booking.customer"})
    Optional<Invoice> findByBookingId(Long bookingId);
}