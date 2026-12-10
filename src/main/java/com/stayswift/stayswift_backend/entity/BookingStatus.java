package com.stayswift.stayswift_backend.entity;

import java.util.Set;

public enum BookingStatus {
    BOOKED,        // reserved, guest hasn't arrived yet
    CHECKED_IN,    // guest is staying now (Step 8)
    CHECKED_OUT,   // stay finished (Step 8)
    CANCELLED;     // cancelled before check-in

    /** Bookings in these states occupy the room. CANCELLED and CHECKED_OUT don't. */
    public static final Set<BookingStatus> ACTIVE = Set.of(BOOKED, CHECKED_IN);
}