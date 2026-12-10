package com.stayswift.stayswift_backend.repository;

import com.stayswift.stayswift_backend.entity.BookingStatus;        // NEW
import com.stayswift.stayswift_backend.entity.Room;
import jakarta.persistence.LockModeType;                             // NEW
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;                 // NEW
import org.springframework.data.jpa.repository.Query;                // NEW
import org.springframework.data.repository.query.Param;              // NEW

import java.time.LocalDate;                                          // NEW
import java.util.Collection;                                         // NEW
import java.util.List;
import java.util.Optional;                                           // NEW

public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelIdOrderByRoomNumberAsc(Long hotelId);

    boolean existsByHotelIdAndRoomNumber(Long hotelId, String roomNumber);

    // NEW: rooms of a hotel that are active, big enough,
    // and have NO active booking overlapping the dates. Cheapest first.
    @Query("""
            SELECT r FROM Room r
            WHERE r.hotel.id = :hotelId
              AND r.active = true
              AND r.capacity >= :guests
              AND NOT EXISTS (
                  SELECT b.id FROM Booking b
                  WHERE b.room = r
                    AND b.status IN :activeStatuses
                    AND b.checkInDate < :checkOut
                    AND b.checkOutDate > :checkIn
              )
            ORDER BY r.pricePerNight ASC
            """)
    List<Room> findAvailableRooms(@Param("hotelId") Long hotelId,
                                  @Param("checkIn") LocalDate checkIn,
                                  @Param("checkOut") LocalDate checkOut,
                                  @Param("guests") int guests,
                                  @Param("activeStatuses") Collection<BookingStatus> activeStatuses);

    // NEW: load a room AND lock its row until the transaction ends.
    // Other requests trying to lock the same room must wait.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Room r WHERE r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}