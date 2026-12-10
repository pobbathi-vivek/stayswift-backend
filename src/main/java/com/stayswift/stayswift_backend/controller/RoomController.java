package com.stayswift.stayswift_backend.controller;

import com.stayswift.stayswift_backend.dto.RoomRequest;
import com.stayswift.stayswift_backend.dto.RoomResponse;
import com.stayswift.stayswift_backend.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/hotels/{hotelId}/rooms")
    public List<RoomResponse> getRooms(@PathVariable("hotelId") Long hotelId) {
        return roomService.getRoomsOfHotel(hotelId);
    }

    @PostMapping("/hotels/{hotelId}/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse addRoom(@PathVariable("hotelId") Long hotelId,
                                @Valid @RequestBody RoomRequest request) {
        return roomService.addRoom(hotelId, request);
    }

    @PutMapping("/rooms/{roomId}")
    public RoomResponse updateRoom(@PathVariable("roomId") Long roomId,
                                   @Valid @RequestBody RoomRequest request) {
        return roomService.updateRoom(roomId, request);
    }

    @DeleteMapping("/rooms/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoom(@PathVariable("roomId") Long roomId) {
        roomService.deleteRoom(roomId);
    }
}