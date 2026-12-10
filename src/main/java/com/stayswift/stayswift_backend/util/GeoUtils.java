package com.stayswift.stayswift_backend.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Small helpers for distances and Google Maps links */
public final class GeoUtils {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoUtils() {
        // utility class: no objects needed
    }

    /** Straight-line distance between two points on Earth (Haversine formula), in km */
    public static double distanceKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    /**
     * Link that opens Google Maps. Uses exact coordinates when we have them,
     * otherwise searches by hotel name + address. Needs no API key.
     */
    public static String mapsUrl(Double latitude, Double longitude, String name, String address) {
        String query = (latitude != null && longitude != null)
                ? latitude + "," + longitude
                : name + ", " + address;
        return "https://www.google.com/maps/search/?api=1&query="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }
}