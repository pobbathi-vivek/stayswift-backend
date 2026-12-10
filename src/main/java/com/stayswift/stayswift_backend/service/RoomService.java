package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.dto.RoomRequest;
import com.stayswift.stayswift_backend.dto.RoomResponse;
import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.entity.Room;
import com.stayswift.stayswift_backend.exception.ConflictException;
import com.stayswift.stayswift_backend.exception.ResourceNotFoundException;
import com.stayswift.stayswift_backend.repository.RoomRepository;
import com.stayswift.stayswift_backend.repository.BookingRepository;   // NEW
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelService hotelService;
    private final BookingRepository bookingRepository;
    private final AccessService accessService;


    public RoomService(RoomRepository roomRepository, HotelService hotelService, BookingRepository bookingRepository, AccessService accessService) {
        this.roomRepository = roomRepository;
        this.hotelService = hotelService;
        this.bookingRepository = bookingRepository;
        this.accessService = accessService;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> getRoomsOfHotel(Long hotelId) {
        hotelService.findHotel(hotelId); // 404 if hotel doesn't exist
        return roomRepository.findByHotelIdOrderByRoomNumberAsc(hotelId)
                .stream().map(RoomResponse::from).toList();
    }

    @Transactional
    public RoomResponse addRoom(Long hotelId, RoomRequest request) {
        accessService.requireHotelAccess(hotelId);
        Hotel hotel = hotelService.findHotel(hotelId);
        String roomNumber = request.roomNumber().trim();

        if (roomRepository.existsByHotelIdAndRoomNumber(hotelId, roomNumber)) {
            throw new ConflictException("Room " + roomNumber + " already exists in this hotel");
        }

        Room room = new Room(hotel, roomNumber, request.type(),
                request.pricePerNight(), request.capacity(), request.description());
        return RoomResponse.from(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateRoom(Long roomId, RoomRequest request) {
        accessService.requireHotelAccess(roomId);
        Room room = findRoom(roomId);
        String roomNumber = request.roomNumber().trim();

        boolean numberChanged = !room.getRoomNumber().equals(roomNumber);
        if (numberChanged && roomRepository.existsByHotelIdAndRoomNumber(
                room.getHotel().getId(), roomNumber)) {
            throw new ConflictException("Room " + roomNumber + " already exists in this hotel");
        }

        room.setRoomNumber(roomNumber);
        room.setType(request.type());
        room.setPricePerNight(request.pricePerNight());
        room.setCapacity(request.capacity());
        room.setDescription(request.description());
        if (request.active() != null) {
            room.setActive(request.active());
        }
        return RoomResponse.from(room);
    }

    @Transactional
    public void deleteRoom(Long roomId) {
        accessService.requireRoomAccess(roomId);
        Room room = findRoom(roomId);
        // NEW: keep booking history safe
        if (bookingRepository.existsByRoomId(roomId)) {
            throw new ConflictException("Room " + room.getRoomNumber()
                    + " has bookings and can't be deleted. Set it inactive instead.");
        }
        roomRepository.delete(room);
    }

    private Room findRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", roomId));
    }
}