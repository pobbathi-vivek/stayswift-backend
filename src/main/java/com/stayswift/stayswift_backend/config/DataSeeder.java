package com.stayswift.stayswift_backend.config;

import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.entity.Room;
import com.stayswift.stayswift_backend.entity.RoomType;
import com.stayswift.stayswift_backend.repository.HotelRepository;
import com.stayswift.stayswift_backend.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Order(1)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public DataSeeder(HotelRepository hotelRepository, RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (hotelRepository.count() > 0) {
            log.info("Sample data already present, skipping");
            return;
        }

        addHotel("Sunrise Residency", "Bengaluru", "MG Road, Bengaluru, Karnataka",
                "Business hotel close to the metro and Cubbon Park.", 4, 1800);
        addHotel("Green Valley Inn", "Bengaluru", "5th Block, Koramangala, Bengaluru, Karnataka",
                "Budget-friendly stay near cafes and startups.", 3, 1200);

        addHotel("Sea Breeze Resort", "Goa", "Calangute Beach Road, Calangute, Goa",
                "Beachside resort with a pool, 2 minutes from the sea.", 4, 2500);
        addHotel("Palm Grove Stay", "Goa", "Fontainhas, Panaji, Goa",
                "Heritage-style stay in the Latin Quarter.", 3, 1500);

        addHotel("Harbour View Hotel", "Mumbai", "Colaba Causeway, Colaba, Mumbai, Maharashtra",
                "Sea-facing rooms near the Gateway of India.", 5, 4000);
        addHotel("Metro Comfort Suites", "Mumbai", "Andheri East, Mumbai, Maharashtra",
                "Close to the airport, ideal for business trips.", 3, 2200);

        addHotel("Pink City Haveli", "Jaipur", "MI Road, Jaipur, Rajasthan",
                "Traditional haveli with rooftop dining.", 4, 2000);
        addHotel("Desert Rose Inn", "Jaipur", "Amer Road, Jaipur, Rajasthan",
                "Quiet stay on the way to Amer Fort.", 3, 1300);

        log.info("Sample hotels and rooms created");
    }

    // Creates a hotel with 5 rooms, priced from the hotel's base price
    private void addHotel(String name, String city, String address, String description,
                          int stars, int basePrice) {
        Hotel hotel = hotelRepository.save(new Hotel(name, city, address, description, stars));

        addRoom(hotel, "101", RoomType.SINGLE, basePrice, 1, "Cozy single room");
        addRoom(hotel, "201", RoomType.DOUBLE, basePrice * 16 / 10, 2, "Double room with queen bed");
        addRoom(hotel, "202", RoomType.DOUBLE, basePrice * 16 / 10, 2, "Double room with twin beds");
        addRoom(hotel, "301", RoomType.DELUXE, basePrice * 25 / 10, 3, "Deluxe room with a view");
        addRoom(hotel, "401", RoomType.SUITE, basePrice * 4, 4, "Suite with separate living area");
    }

    private void addRoom(Hotel hotel, String number, RoomType type, int price,
                         int capacity, String description) {
        roomRepository.save(new Room(hotel, number, type, BigDecimal.valueOf(price), capacity, description));
    }
}