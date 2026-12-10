package com.stayswift.stayswift_backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "bookings",
        indexes = {
                // speeds up the overlap check: "bookings of room X between these dates"
                @Index(name = "idx_booking_room_dates", columnList = "room_id, check_in_date, check_out_date"),
                // speeds up "my bookings"
                @Index(name = "idx_booking_customer", columnList = "customer_id")
        }
)
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many bookings → one room
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Many bookings → one customer
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Column(name = "check_out_date", nullable = false)
    private LocalDate checkOutDate;

    @Column(nullable = false)
    private int numberOfGuests;

    // Price copied at booking time. If the hotel changes the room price later,
    // this booking keeps the price the customer agreed to.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime cancelledAt;

    private LocalDateTime actualCheckInAt;    // NEW: when the guest really arrived
    private LocalDateTime actualCheckOutAt;   // NEW: when the guest really left

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    public Booking() {
    }

    public Booking(Room room, Customer customer, LocalDate checkInDate, LocalDate checkOutDate,
                   int numberOfGuests, BigDecimal pricePerNight, BigDecimal totalPrice) {
        this.room = room;
        this.customer = customer;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.pricePerNight = pricePerNight;
        this.totalPrice = totalPrice;
    }

    // ---------- getters ----------

    public Long getId() {
        return id;
    }
    public Room getRoom() { return room; }
    public Customer getCustomer() { return customer; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getNumberOfGuests() { return numberOfGuests; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public BookingStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }



    // ---------- setters (only what can change after booking) ----------

    public void setStatus(BookingStatus status) { this.status = status; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }

    public LocalDateTime getActualCheckInAt() { return actualCheckInAt; }               // NEW
    public void setActualCheckInAt(LocalDateTime actualCheckInAt) {                      // NEW
        this.actualCheckInAt = actualCheckInAt;
    }

    public LocalDateTime getActualCheckOutAt() { return actualCheckOutAt; }             // NEW
    public void setActualCheckOutAt(LocalDateTime actualCheckOutAt) {                    // NEW
        this.actualCheckOutAt = actualCheckOutAt;
    }
}