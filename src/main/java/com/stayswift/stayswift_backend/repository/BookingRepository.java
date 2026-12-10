package com.stayswift.stayswift_backend.repository;

import com.stayswift.stayswift_backend.entity.Booking;
import com.stayswift.stayswift_backend.entity.BookingStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    /** Does this room already have an active booking that overlaps these dates? */
    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM Booking b
            WHERE b.room.id = :roomId
              AND b.status IN :activeStatuses
              AND b.checkInDate < :checkOut
              AND b.checkOutDate > :checkIn
            """)
    boolean existsOverlappingBooking(@Param("roomId") Long roomId,
                                     @Param("checkIn") LocalDate checkIn,
                                     @Param("checkOut") LocalDate checkOut,
                                     @Param("activeStatuses") Collection<BookingStatus> activeStatuses);

    /** A customer's bookings, newest stay first. Loads room, hotel and customer in the same query. */
    @EntityGraph(attributePaths = {"room", "room.hotel", "customer"})
    List<Booking> findByCustomerIdOrderByCheckInDateDesc(Long customerId);

    /** All bookings of one hotel, earliest stay first. */
    @EntityGraph(attributePaths = {"room", "room.hotel", "customer"})
    List<Booking> findByRoomHotelIdOrderByCheckInDateAsc(Long hotelId);

    /** Used to stop deleting a room that has booking history. */
    boolean existsByRoomId(Long roomId);
}