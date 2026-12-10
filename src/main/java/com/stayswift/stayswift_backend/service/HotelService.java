package com.stayswift.stayswift_backend.service;

import com.stayswift.stayswift_backend.dto.HotelRequest;
import com.stayswift.stayswift_backend.dto.HotelResponse;
import com.stayswift.stayswift_backend.dto.NearbyHotelResponse;
import com.stayswift.stayswift_backend.entity.Hotel;
import com.stayswift.stayswift_backend.exception.BadRequestException;
import com.stayswift.stayswift_backend.exception.ResourceNotFoundException;
import com.stayswift.stayswift_backend.repository.HotelRepository;
import com.stayswift.stayswift_backend.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final GeocodingService geocodingService;
    private final AccessService accessService;

    public HotelService(HotelRepository hotelRepository, GeocodingService geocodingService, AccessService accessService) {
        this.hotelRepository = hotelRepository;
        this.geocodingService = geocodingService;
        this.accessService = accessService;                       // NEW line

    }

    @Transactional(readOnly = true)
    public List<HotelResponse> getHotels(String city) {
        List<Hotel> hotels = (city == null || city.isBlank())
                ? hotelRepository.findByActiveTrueOrderByIdAsc()
                : hotelRepository.findByCityIgnoreCaseAndActiveTrueOrderByIdAsc(city.trim());
        return hotels.stream().map(HotelResponse::from).toList();
    }

    // The active hotels owned by the logged-in user
    @Transactional(readOnly = true)
    public List<HotelResponse> getMyHotels() {
        return hotelRepository.findByOwnerIdAndActiveTrueOrderByIdAsc(accessService.currentUserId())
                .stream().map(HotelResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public HotelResponse getHotel(Long id) {

        return HotelResponse.from(findHotel(id));
    }

    @Transactional
    public HotelResponse createHotel(HotelRequest request) {
        Hotel hotel = new Hotel(request.name().trim(), request.city().trim(), request.address().trim(),
                request.description(), request.starRating());
        applyLocation(hotel);   // NEW: address → latitude/longitude
        accessService.assignOwner(hotel);   // NEW: the creator becomes the owner
        return HotelResponse.from(hotelRepository.save(hotel));
    }

    @Transactional
    public HotelResponse updateHotel(Long id, HotelRequest request) {
        accessService.requireHotelAccess(id);
        Hotel hotel = findHotel(id);
        String newAddress = request.address().trim();
        String newCity = request.city().trim();

        // Only call Google again if the location actually changed (or was never found)
        boolean locationChanged = !hotel.getAddress().equals(newAddress)
                || !hotel.getCity().equalsIgnoreCase(newCity)
                || hotel.getLatitude() == null;

        hotel.setName(request.name().trim());
        hotel.setCity(newCity);
        hotel.setAddress(newAddress);
        hotel.setDescription(request.description());
        hotel.setStarRating(request.starRating());

        if (locationChanged) {
            applyLocation(hotel);
        }
        return HotelResponse.from(hotel);
    }

    @Transactional
    public void deleteHotel(Long id) {
        accessService.requireHotelAccess(id);
        findHotel(id).setActive(false);
    }

    // NEW: hotels within radiusKm of a point, nearest first
    @Transactional(readOnly = true)
    public List<NearbyHotelResponse> getNearbyHotels(double lat, double lng, double radiusKm) {
        if (lat < -90 || lat > 90) {
            throw new BadRequestException("Latitude must be between -90 and 90");
        }
        if (lng < -180 || lng > 180) {
            throw new BadRequestException("Longitude must be between -180 and 180");
        }
        if (radiusKm <= 0 || radiusKm > 100) {
            throw new BadRequestException("Radius must be more than 0 and at most 100 km");
        }

        return hotelRepository.findNearby(lat, lng, radiusKm).stream()
                .map(h -> NearbyHotelResponse.from(h,
                        GeoUtils.distanceKm(lat, lng, h.getLatitude(), h.getLongitude())))
                .toList();
    }

    // NEW: find coordinates for hotels that don't have them (used at startup)
    @Transactional
    public int fillMissingLocations() {
        int filled = 0;
        for (Hotel hotel : hotelRepository.findByLatitudeIsNullOrLongitudeIsNull()) {
            applyLocation(hotel);
            if (hotel.getLatitude() != null) {
                filled++;
            }
        }
        return filled;
    }

    Hotel findHotel(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", id));
    }

    // Ask Google for coordinates; if it fails, clear them (old ones would be wrong)
    private void applyLocation(Hotel hotel) {
        String fullAddress = hotel.getAddress() + ", " + hotel.getCity();
        geocodingService.geocode(fullAddress).ifPresentOrElse(
                coordinates -> {
                    hotel.setLatitude(coordinates.latitude());
                    hotel.setLongitude(coordinates.longitude());
                },
                () -> {
                    hotel.setLatitude(null);
                    hotel.setLongitude(null);
                });
    }
}