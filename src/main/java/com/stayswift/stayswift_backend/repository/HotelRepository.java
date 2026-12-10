package com.stayswift.stayswift_backend.repository;

import com.stayswift.stayswift_backend.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findByActiveTrueOrderByIdAsc();
    List<Hotel> findByOwnerIdAndActiveTrueOrderByIdAsc(Long ownerId);

    List<Hotel> findByCityIgnoreCaseAndActiveTrueOrderByIdAsc(String city);

    // Hotels that don't have a location yet
    List<Hotel> findByLatitudeIsNullOrLongitudeIsNull();

    /**
     * Active hotels within radiusKm of (lat, lng), nearest first.
     * Uses the Haversine formula directly in PostgreSQL.
     * 6371 = Earth's radius in km. least(1.0, ...) protects acos() from tiny rounding errors.
     */
    @Query(value = """
            SELECT h.* FROM hotels h
            WHERE h.active = true
              AND h.latitude IS NOT NULL
              AND h.longitude IS NOT NULL
              AND 6371 * acos(least(1.0,
                    cos(radians(:lat)) * cos(radians(h.latitude))
                    * cos(radians(h.longitude) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(h.latitude)))) <= :radiusKm
            ORDER BY 6371 * acos(least(1.0,
                    cos(radians(:lat)) * cos(radians(h.latitude))
                    * cos(radians(h.longitude) - radians(:lng))
                    + sin(radians(:lat)) * sin(radians(h.latitude))))
            """, nativeQuery = true)
    List<Hotel> findNearby(@Param("lat") double lat,
                           @Param("lng") double lng,
                           @Param("radiusKm") double radiusKm);
}