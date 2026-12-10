package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Room;
import com.stayswift.stayswift_backend.entity.RoomType;

import java.math.BigDecimal;

public record RoomResponse(
        Long id,
        Long hotelId,
        String hotelName,
        String roomNumber,
        RoomType type,
        BigDecimal pricePerNight,
        int capacity,
        String description,
        boolean active
) {
    public static RoomResponse from(Room r) {
        return new RoomResponse(r.getId(), r.getHotel().getId(), r.getHotel().getName(),
                r.getRoomNumber(), r.getType(), r.getPricePerNight(),
                r.getCapacity(), r.getDescription(), r.isActive());
    }
}