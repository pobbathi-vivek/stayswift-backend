package com.stayswift.stayswift_backend.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Converts an address into latitude/longitude using Google's Geocoding API.
 * Never throws: if anything goes wrong it logs a warning and returns empty,
 * so saving a hotel never fails because of Google.
 */
@Service
public class GeocodingService {

    private static final Logger log = LoggerFactory.getLogger(GeocodingService.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String geocodingUrl;

    public GeocodingService(@Value("${google.maps.api-key:}") String apiKey,
                            @Value("${google.maps.geocoding-url}") String geocodingUrl) {
        this.apiKey = apiKey;
        this.geocodingUrl = geocodingUrl;

        // Don't let a slow Google response hang our API
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));

        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    public Optional<Coordinates> geocode(String address) {
        if (!isEnabled()) {
            log.warn("GOOGLE_MAPS_API_KEY is not set - skipping geocoding for '{}'", address);
            return Optional.empty();
        }

        try {
            // {address} and {key} are safely URL-encoded by RestClient
            GeocodingResponse response = restClient.get()
                    .uri(geocodingUrl + "?address={address}&key={key}", address, apiKey)
                    .retrieve()
                    .body(GeocodingResponse.class);

            if (response == null || !"OK".equals(response.status())
                    || response.results() == null || response.results().isEmpty()) {
                log.warn("Geocoding failed for '{}': status={}, message={}",
                        address,
                        response == null ? "no response" : response.status(),
                        response == null ? "-" : response.errorMessage());
                return Optional.empty();
            }

            Location location = response.results().get(0).geometry().location();
            log.info("Geocoded '{}' -> {}, {}", address, location.lat(), location.lng());
            return Optional.of(new Coordinates(location.lat(), location.lng()));

        } catch (RestClientException ex) {
            // Log only the type: the full message contains the URL, which includes our API key
            log.warn("Could not reach Google Geocoding API for '{}' ({})",
                    address, ex.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    /** What we return to the rest of the app */
    public record Coordinates(double latitude, double longitude) {
    }

    // ---- Shapes of Google's JSON response (only the fields we need) ----

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingResponse(String status,
                             List<Result> results,
                             @JsonProperty("error_message") String errorMessage) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Result(Geometry geometry) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Geometry(Location location) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Location(double lat, double lng) {
    }
}