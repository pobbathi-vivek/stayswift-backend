package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.entity.Customer;
import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.repository.BookingRepository;
import com.stayswift.stayswift_backend.repository.CustomerRepository;
import com.stayswift.stayswift_backend.repository.HotelRepository;
import com.stayswift.stayswift_backend.repository.RoomRepository;
import com.stayswift.stayswift_backend.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    public AccessService(HotelRepository hotelRepository,
                         RoomRepository roomRepository,
                         BookingRepository bookingRepository,
                         CustomerRepository customerRepository,
                         UserRepository userRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
    }

    // If the record doesn't exist we return quietly, so the real operation still gives its normal 404.

    @Transactional(readOnly = true)
    public void requireHotelAccess(Long hotelId) {
        if (isAdmin()) return;
        hotelRepository.findById(hotelId).ifPresent(this::checkHotelOwner);
    }

    @Transactional(readOnly = true)
    public void requireRoomAccess(Long roomId) {
        if (isAdmin()) return;
        roomRepository.findById(roomId).ifPresent(room -> checkHotelOwner(room.getHotel()));
    }

    @Transactional(readOnly = true)
    public void requireBookingHotelAccess(Long bookingId) {
        if (isAdmin()) return;
        bookingRepository.findById(bookingId)
                .ifPresent(b -> checkHotelOwner(b.getRoom().getHotel()));
    }

    @Transactional(readOnly = true)
    public void requireCustomerAccess(Long customerId) {
        if (isAdmin()) return;
        customerRepository.findById(customerId).ifPresent(this::checkCustomerOwner);
    }

    @Transactional(readOnly = true)
    public void requireBookingCustomerAccess(Long bookingId) {
        if (isAdmin()) return;
        bookingRepository.findById(bookingId)
                .ifPresent(b -> checkCustomerOwner(b.getCustomer()));
    }

    // The guest or the hotel's owner may view a booking (and its invoice)
    @Transactional(readOnly = true)
    public void requireBookingViewAccess(Long bookingId) {
        if (isAdmin()) return;
        bookingRepository.findById(bookingId).ifPresent(b -> {
            boolean isGuest = isOwnCustomer(b.getCustomer());
            boolean isHotelOwner = isOwnHotel(b.getRoom().getHotel());
            if (!isGuest && !isHotelOwner) {
                throw new AccessDeniedException("You cannot view this booking");
            }
        });
    }

    // Called when a record is created: the creator becomes its owner
    @Transactional
    public void assignOwner(Hotel hotel) {
        if (hasRole("HOTEL_OWNER")) {
            hotel.setOwner(userRepository.getReferenceById(currentUserId()));
        }
    }

    @Transactional
    public void assignUser(Customer customer) {
        if (hasRole("CUSTOMER")) {
            customer.setUser(userRepository.getReferenceById(currentUserId()));
        }
    }

    // ---------- helpers ----------

    private void checkHotelOwner(Hotel hotel) {
        if (!isOwnHotel(hotel)) {
            throw new AccessDeniedException("You can only manage your own hotels");
        }
    }

    private void checkCustomerOwner(Customer customer) {
        if (!isOwnCustomer(customer)) {
            throw new AccessDeniedException("You can only act for your own customer profile");
        }
    }

    private boolean isOwnHotel(Hotel hotel) {
        return hotel.getOwner() != null && hotel.getOwner().getId().equals(currentUserId());
    }

    private boolean isOwnCustomer(Customer customer) {
        return customer.getUser() != null && customer.getUser().getId().equals(currentUserId());
    }

    private boolean isAdmin() {
        return hasRole("ADMIN");
    }

    private boolean hasRole(String role) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    // The JWT's "sub" claim is the user id (set in JwtService)
    public Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }
        throw new AccessDeniedException("Not authenticated");
    }
}