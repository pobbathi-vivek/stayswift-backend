package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Booking;
import com.stayswift.stayswift_backend.entity.BookingStatus;
import com.stayswift.stayswift_backend.entity.Customer;
import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.entity.Room;
import com.stayswift.stayswift_backend.entity.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public record BookingResponse(
        Long id,
        Long hotelId,
        String hotelName,
        Long roomId,
        String roomNumber,
        RoomType roomType,
        Long customerId,
        String customerName,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        long nights,
        int numberOfGuests,
        BigDecimal pricePerNight,
        BigDecimal totalPrice,
        BookingStatus status,
        LocalDateTime createdAt,
        LocalDateTime cancelledAt,
        LocalDateTime actualCheckInAt,
        LocalDateTime actualCheckOutAt
) {
    public static BookingResponse from(Booking b) {
        Room room = b.getRoom();
        Hotel hotel = room.getHotel();
        Customer customer = b.getCustomer();
        return new BookingResponse(
                b.getId(),
                hotel.getId(),
                hotel.getName(),
                room.getId(),
                room.getRoomNumber(),
                room.getType(),
                customer.getId(),
                customer.getFullName(),
                b.getCheckInDate(),
                b.getCheckOutDate(),
                ChronoUnit.DAYS.between(b.getCheckInDate(), b.getCheckOutDate()),
                b.getNumberOfGuests(),
                b.getPricePerNight(),
                b.getTotalPrice(),
                b.getStatus(),
                b.getCreatedAt(),
                b.getCancelledAt(),
                b.getActualCheckInAt(),
                b.getActualCheckOutAt()
        );
    }
}