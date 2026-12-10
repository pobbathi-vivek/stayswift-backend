package com.stayswift.stayswift_backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Human-friendly number shown on the bill, e.g. INV-20261128-12
    @Column(nullable = false, unique = true, length = 40)
    private String invoiceNumber;

    // One invoice per booking. unique = true → the database blocks a second invoice
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(nullable = false)
    private long nights;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal roomCharges;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal extraCharges;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    // e.g. 0.1200 = 12%
    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal taxRate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false, updatable = false)
    private LocalDateTime issuedAt;

    @PrePersist
    void onCreate() {
        this.issuedAt = LocalDateTime.now();
    }

    public Invoice() {
    }

    public Invoice(String invoiceNumber, Booking booking, long nights, BigDecimal pricePerNight,
                   BigDecimal roomCharges, BigDecimal extraCharges, BigDecimal subtotal,
                   BigDecimal taxRate, BigDecimal taxAmount, BigDecimal totalAmount) {
        this.invoiceNumber = invoiceNumber;
        this.booking = booking;
        this.nights = nights;
        this.pricePerNight = pricePerNight;
        this.roomCharges = roomCharges;
        this.extraCharges = extraCharges;
        this.subtotal = subtotal;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
    }

    // ---------- getters only: an invoice never changes after it's issued ----------

    public Long getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public Booking getBooking() { return booking; }
    public long getNights() { return nights; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public BigDecimal getRoomCharges() { return roomCharges; }
    public BigDecimal getExtraCharges() { return extraCharges; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxRate() { return taxRate; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
}