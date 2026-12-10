package com.stayswift.stayswift_backend.dto;

import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.util.GeoUtils;

/** A hotel in "nearby" results, with its distance from the searched point */
public record NearbyHotelResponse(
        Long id,
        String name,
        String city,
        String address,
        Integer starRating,
        Double latitude,
        Double longitude,
        String mapsUrl,
        double distanceKm
) {
    public static NearbyHotelResponse from(Hotel h, double distanceKm) {
        double rounded = Math.round(distanceKm * 100.0) / 100.0;   // e.g. 2.37 km
        return new NearbyHotelResponse(
                h.getId(),
                h.getName(),
                h.getCity(),
                h.getAddress(),
                h.getStarRating(),
                h.getLatitude(),
                h.getLongitude(),
                GeoUtils.mapsUrl(h.getLatitude(), h.getLongitude(), h.getName(), h.getAddress()),
                rounded
        );
    }
}