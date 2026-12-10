package com.stayswift.stayswift_backend.controller;

import com.stayswift.stayswift_backend.dto.BookingRequest;
import com.stayswift.stayswift_backend.dto.BookingResponse;
import com.stayswift.stayswift_backend.dto.RoomResponse;
import com.stayswift.stayswift_backend.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.stayswift.stayswift_backend.dto.CheckOutRequest;     // NEW
import com.stayswift.stayswift_backend.dto.InvoiceResponse;     // NEW
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // GET /api/hotels/2/available-rooms?checkIn=2026-12-20&checkOut=2026-12-23&guests=2
    @GetMapping("/hotels/{hotelId}/available-rooms")
    public List<RoomResponse> getAvailableRooms(
            @PathVariable("hotelId") Long hotelId,
            @RequestParam("checkIn") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam("checkOut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(name = "guests", defaultValue = "1") int guests) {
        return bookingService.getAvailableRooms(hotelId, checkIn, checkOut, guests);
    }

    // POST /api/bookings
    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(@Valid @RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    // GET /api/bookings/5
    @GetMapping("/bookings/{id}")
    public BookingResponse getBooking(@PathVariable("id") Long id) {
        return bookingService.getBooking(id);
    }

    // POST /api/bookings/5/cancel
    @PostMapping("/bookings/{id}/cancel")
    public BookingResponse cancelBooking(@PathVariable("id") Long id) {
        return bookingService.cancelBooking(id);
    }

    // POST /api/bookings/5/check-in
    @PostMapping("/bookings/{id}/check-in")
    public BookingResponse checkIn(@PathVariable("id") Long id) {
        return bookingService.checkIn(id);
    }

    // POST /api/bookings/5/check-out    (body optional: {"extraCharges": 750})
    @PostMapping("/bookings/{id}/check-out")
    public InvoiceResponse checkOut(@PathVariable("id") Long id,
                                    @Valid @RequestBody(required = false) CheckOutRequest request) {
        return bookingService.checkOut(id, request == null ? null : request.extraCharges());
    }

    // GET /api/bookings/5/invoice
    @GetMapping("/bookings/{id}/invoice")
    public InvoiceResponse getInvoice(@PathVariable("id") Long id) {
        return bookingService.getInvoice(id);
    }

    // GET /api/customers/1/bookings   ("my bookings")
    @GetMapping("/customers/{customerId}/bookings")
    public List<BookingResponse> getCustomerBookings(@PathVariable("customerId") Long customerId) {
        return bookingService.getCustomerBookings(customerId);
    }

    // GET /api/hotels/2/bookings   (for the hotel / owner)
    @GetMapping("/hotels/{hotelId}/bookings")
    public List<BookingResponse> getHotelBookings(@PathVariable("hotelId") Long hotelId) {
        return bookingService.getHotelBookings(hotelId);
    }
}