package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Booking;
import com.stayswift.stayswift_backend.entity.Invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InvoiceResponse(
        String invoiceNumber,
        Long bookingId,
        String hotelName,
        String roomNumber,
        String customerName,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        long nights,
        BigDecimal pricePerNight,
        BigDecimal roomCharges,
        BigDecimal extraCharges,
        BigDecimal subtotal,
        BigDecimal taxRate,
        BigDecimal taxAmount,
        BigDecimal totalAmount,
        LocalDateTime issuedAt
) {
    public static InvoiceResponse from(Invoice invoice) {
        Booking b = invoice.getBooking();
        return new InvoiceResponse(
                invoice.getInvoiceNumber(),
                b.getId(),
                b.getRoom().getHotel().getName(),
                b.getRoom().getRoomNumber(),
                b.getCustomer().getFullName(),
                b.getCheckInDate(),
                b.getCheckOutDate(),
                invoice.getNights(),
                invoice.getPricePerNight(),
                invoice.getRoomCharges(),
                invoice.getExtraCharges(),
                invoice.getSubtotal(),
                invoice.getTaxRate(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getIssuedAt()
        );
    }
}