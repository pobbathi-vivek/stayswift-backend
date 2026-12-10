package com.stayswift.stayswift_backend.config;

import com.stayswift.stayswift_backend.service.GeocodingService;
import com.stayswift.stayswift_backend.service.HotelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** At startup, finds coordinates for any hotel that doesn't have them yet. */
@Component
@Order(2)   // runs after DataSeeder (@Order(1))
public class LocationBackfill implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LocationBackfill.class);

    private final HotelService hotelService;
    private final GeocodingService geocodingService;

    public LocationBackfill(HotelService hotelService, GeocodingService geocodingService) {
        this.hotelService = hotelService;
        this.geocodingService = geocodingService;
    }

    @Override
    public void run(String... args) {
        if (!geocodingService.isEnabled()) {
            log.warn("Google Maps key not set - hotels will have no coordinates until it is added");
            return;
        }
        int filled = hotelService.fillMissingLocations();
        if (filled > 0) {
            log.info("Added coordinates to {} hotel(s)", filled);
        }
    }
}