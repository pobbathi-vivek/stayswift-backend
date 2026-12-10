package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.entity.Booking;
import com.stayswift.stayswift_backend.entity.Invoice;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Calculates the bill. Kept separate from BookingService so the money logic
 * is in one place and easy to unit-test (Step 11).
 */
@Service
public class BillingService {

    private final BigDecimal taxRate;

    public BillingService(@Value("${stayswift.billing.tax-rate:0.12}") BigDecimal taxRate) {
        if (taxRate.signum() < 0 || taxRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalStateException("stayswift.billing.tax-rate must be between 0 and 1");
        }
        this.taxRate = taxRate;
    }

    public Invoice createInvoice(Booking booking, BigDecimal extraCharges) {
        BigDecimal extras = (extraCharges == null ? BigDecimal.ZERO : extraCharges)
                .setScale(2, RoundingMode.HALF_UP);

        long nights = ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());

        // Room charges come from the price saved at booking time (the price snapshot)
        BigDecimal roomCharges = booking.getTotalPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = roomCharges.add(extras);
        BigDecimal taxAmount = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(taxAmount);

        // e.g. INV-20261128-12  (date + booking id → unique and readable)
        String invoiceNumber = "INV-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + booking.getId();

        return new Invoice(invoiceNumber, booking, nights, booking.getPricePerNight(),
                roomCharges, extras, subtotal, taxRate, taxAmount, totalAmount);
    }
}