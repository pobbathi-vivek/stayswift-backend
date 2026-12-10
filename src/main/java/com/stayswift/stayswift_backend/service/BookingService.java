package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.dto.BookingRequest;
import com.stayswift.stayswift_backend.dto.BookingResponse;
import com.stayswift.stayswift_backend.dto.RoomResponse;
import com.stayswift.stayswift_backend.entity.Booking;
import com.stayswift.stayswift_backend.entity.BookingStatus;
import com.stayswift.stayswift_backend.entity.Customer;
import com.stayswift.stayswift_backend.entity.Room;
import com.stayswift.stayswift_backend.exception.BadRequestException;
import com.stayswift.stayswift_backend.exception.ConflictException;
import com.stayswift.stayswift_backend.exception.ResourceNotFoundException;
import com.stayswift.stayswift_backend.repository.BookingRepository;
import com.stayswift.stayswift_backend.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.stayswift.stayswift_backend.dto.InvoiceResponse;                  // NEW
import com.stayswift.stayswift_backend.entity.Invoice;                       // NEW
import com.stayswift.stayswift_backend.repository.InvoiceRepository;         // NEW

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private static final int MAX_NIGHTS = 30;

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final HotelService hotelService;
    private final CustomerService customerService;
    private final InvoiceRepository invoiceRepository;      // NEW
    private final BillingService billingService;            // NEW
    private final AccessService accessService;                   // NEW field

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository,
                          HotelService hotelService, CustomerService customerService, InvoiceRepository invoiceRepository,               // NEW
                          BillingService billingService, AccessService accessService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.hotelService = hotelService;
        this.customerService = customerService;
        this.invoiceRepository = invoiceRepository;                          // NEW
        this.billingService = billingService;
        this.accessService = accessService;                       // NEW line

    }

    // ---------- Search ----------

    @Transactional(readOnly = true)
    public List<RoomResponse> getAvailableRooms(Long hotelId, LocalDate checkIn,
                                                LocalDate checkOut, int guests) {
        validateDates(checkIn, checkOut);
        if (guests < 1) {
            throw new BadRequestException("Guests must be at least 1");
        }
        hotelService.findHotel(hotelId); // 404 if the hotel doesn't exist

        return roomRepository.findAvailableRooms(hotelId, checkIn, checkOut, guests, BookingStatus.ACTIVE)
                .stream().map(RoomResponse::from).toList();
    }

    // ---------- Book ----------

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        LocalDate checkIn = request.checkInDate();
        LocalDate checkOut = request.checkOutDate();
        validateDates(checkIn, checkOut);
        accessService.requireCustomerAccess(request.customerId());

        Customer customer = customerService.findCustomer(request.customerId());

        // Lock the room row: other bookings for THIS room wait until we commit
        Room room = roomRepository.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.roomId()));

        if (!room.isActive() || !room.getHotel().isActive()) {
            throw new BadRequestException("Room " + room.getRoomNumber() + " is not available for booking");
        }
        if (request.numberOfGuests() > room.getCapacity()) {
            throw new BadRequestException("Room " + room.getRoomNumber() + " allows at most "
                    + room.getCapacity() + " guest(s)");
        }
        if (bookingRepository.existsOverlappingBooking(room.getId(), checkIn, checkOut, BookingStatus.ACTIVE)) {
            throw new ConflictException("Room " + room.getRoomNumber()
                    + " is already booked for some of these dates");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking(room, customer, checkIn, checkOut,
                request.numberOfGuests(), room.getPricePerNight(), totalPrice);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ---------- View ----------

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
        return BookingResponse.from(findBooking(id));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getCustomerBookings(Long customerId) {
        customerService.findCustomer(customerId); // 404 if the customer doesn't exist
        return bookingRepository.findByCustomerIdOrderByCheckInDateDesc(customerId)
                .stream().map(BookingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getHotelBookings(Long hotelId) {
        hotelService.findHotel(hotelId); // 404 if the hotel doesn't exist
        return bookingRepository.findByRoomHotelIdOrderByCheckInDateAsc(hotelId)
                .stream().map(BookingResponse::from).toList();
    }

    // ---------- Cancel ----------

    @Transactional
    public BookingResponse cancelBooking(Long id) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new BadRequestException("Only BOOKED bookings can be cancelled (current status: "
                    + booking.getStatus() + ")");
        }
        if (!LocalDate.now().isBefore(booking.getCheckInDate())) {
            throw new BadRequestException("Bookings can only be cancelled before the check-in date");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        return BookingResponse.from(booking);
    }

    // ---------- Check-in / Check-out ----------

    @Transactional
    public BookingResponse checkIn(Long id) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.BOOKED) {
            throw new BadRequestException("Only BOOKED bookings can be checked in (current status: "
                    + booking.getStatus() + ")");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(booking.getCheckInDate())) {
            throw new BadRequestException("Check-in is not allowed before " + booking.getCheckInDate());
        }
        if (!today.isBefore(booking.getCheckOutDate())) {
            throw new BadRequestException("This booking's dates have already passed");
        }

        booking.setStatus(BookingStatus.CHECKED_IN);
        booking.setActualCheckInAt(LocalDateTime.now());
        return BookingResponse.from(booking);
    }

    @Transactional
    public InvoiceResponse checkOut(Long id, BigDecimal extraCharges) {
        Booking booking = findBooking(id);

        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new BadRequestException("Only CHECKED_IN bookings can be checked out (current status: "
                    + booking.getStatus() + ")");
        }

        booking.setStatus(BookingStatus.CHECKED_OUT);
        booking.setActualCheckOutAt(LocalDateTime.now());

        // Status change and invoice are saved together: if the invoice fails,
        // the status change is rolled back too (@Transactional)
        Invoice invoice = invoiceRepository.save(billingService.createInvoice(booking, extraCharges));
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Long bookingId) {
        findBooking(bookingId); // 404 if the booking doesn't exist
        return invoiceRepository.findByBookingId(bookingId)
                .map(InvoiceResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invoice for booking", bookingId));
    }

    // ---------- Helpers ----------

    Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    private void validateDates(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn.isBefore(LocalDate.now())) {
            throw new BadRequestException("Check-in date cannot be in the past");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BadRequestException("Check-out date must be after the check-in date");
        }
        if (ChronoUnit.DAYS.between(checkIn, checkOut) > MAX_NIGHTS) {
            throw new BadRequestException("A booking can be at most " + MAX_NIGHTS + " nights");
        }
    }
}