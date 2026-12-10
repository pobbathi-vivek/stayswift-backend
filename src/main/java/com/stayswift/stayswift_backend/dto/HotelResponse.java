package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.util.GeoUtils;

import java.time.LocalDateTime;

public record HotelResponse(
        Long id,
        String name,
        String city,
        String address,
        String description,
        Double latitude,
        Double longitude,
        String mapsUrl,
        Integer starRating,
        boolean active,
        LocalDateTime createdAt
) {
    public static HotelResponse from(Hotel h) {
        return new HotelResponse(
                h.getId(),
                h.getName(),
                h.getCity(),
                h.getAddress(),
                h.getDescription(),
                h.getLatitude(),
                h.getLongitude(),
                GeoUtils.mapsUrl(h.getLatitude(), h.getLongitude(), h.getName(), h.getAddress()),
                h.getStarRating(),
                h.isActive(),
                h.getCreatedAt()
        );
    }
}