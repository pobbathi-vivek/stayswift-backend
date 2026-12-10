package com.stayswift.stayswift_backend.controller;

import com.stayswift.stayswift_backend.dto.HotelRequest;
import com.stayswift.stayswift_backend.dto.HotelResponse;
import com.stayswift.stayswift_backend.dto.NearbyHotelResponse;
import com.stayswift.stayswift_backend.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // GET /api/hotels  or  /api/hotels?city=Goa
    @GetMapping
    public List<HotelResponse> getHotels(@RequestParam(required = false) String city) {
        return hotelService.getHotels(city);
    }

    // NEW: GET /api/hotels/nearby?lat=12.97&lng=77.60&radiusKm=5
    @GetMapping("/nearby")
    public List<NearbyHotelResponse> getNearbyHotels(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng,
            @RequestParam(name = "radiusKm", defaultValue = "5") double radiusKm) {
        return hotelService.getNearbyHotels(lat, lng, radiusKm);
    }

    // GET /api/hotels/mine   (the logged-in owner's own hotels)
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER','ADMIN')")
    public List<HotelResponse> getMyHotels() {
        return hotelService.getMyHotels();
    }

    // GET /api/hotels/2
    @GetMapping("/{id}")
    public HotelResponse getHotel(@PathVariable("id") Long id) {
        return hotelService.getHotel(id);
    }

    // POST /api/hotels
    @PostMapping
    @PreAuthorize("hasAnyRole('HOTEL_OWNER','ADMIN')")     // NEW
    @ResponseStatus(HttpStatus.CREATED)
    public HotelResponse createHotel(@Valid @RequestBody HotelRequest request) {
        return hotelService.createHotel(request);
    }

    // PUT /api/hotels/2
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER','ADMIN')")     // NEW
    public HotelResponse updateHotel(@PathVariable("id") Long id,
                                     @Valid @RequestBody HotelRequest request) {
        return hotelService.updateHotel(id, request);
    }

    // DELETE /api/hotels/2
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('HOTEL_OWNER','ADMIN')")     // NEW
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHotel(@PathVariable("id") Long id) {
        hotelService.deleteHotel(id);
    }
}