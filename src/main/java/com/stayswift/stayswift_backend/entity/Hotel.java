package com.stayswift.stayswift_backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;



    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(length = 1000)
    private String description;

    // Filled automatically from the address in Step 5 (Google Geocoding)
    private Double latitude;
    private Double longitude;

    // 1 to 5 stars
    private Integer starRating;

    // false = hidden from search (hotel closed or blocked by admin)
    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Runs automatically just before the row is first saved
    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // JPA needs a no-argument constructor
    public Hotel() {
    }

    public Hotel(String name, String city, String address, String description, Integer starRating) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.description = description;
        this.starRating = starRating;
    }

    // ---------- getters and setters ----------

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Integer getStarRating() { return starRating; }
    public void setStarRating(Integer starRating) { this.starRating = starRating; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}