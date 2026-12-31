package com.planxtour.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "destinations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"name", "state_or_ut"}),
    indexes = {
        @Index(name = "idx_destinations_state", columnList = "state_or_ut"),
        @Index(name = "idx_destinations_category", columnList = "category")
    })
public class Destination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "state_or_ut", nullable = false, length = 100)
    private String stateOrUt;

    @Column(name = "region_type", nullable = false, length = 10)
    private String regionType; // STATE or UT

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(name = "best_season", nullable = false, length = 120)
    private String bestSeason;

    @Column(name = "estimated_daily_budget", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedDailyBudget;

    @Column(name = "accommodation_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal accommodationPerDay = BigDecimal.valueOf(1500);

    @Column(name = "food_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal foodPerDay = BigDecimal.valueOf(700);

    @Column(name = "transport_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal transportPerDay = BigDecimal.valueOf(500);

    @Column(name = "sightseeing_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal sightseeingPerDay = BigDecimal.valueOf(300);

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStateOrUt() { return stateOrUt; }
    public void setStateOrUt(String stateOrUt) { this.stateOrUt = stateOrUt; }
    public String getRegionType() { return regionType; }
    public void setRegionType(String regionType) { this.regionType = regionType; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getBestSeason() { return bestSeason; }
    public void setBestSeason(String bestSeason) { this.bestSeason = bestSeason; }
    public BigDecimal getEstimatedDailyBudget() { return estimatedDailyBudget; }
    public void setEstimatedDailyBudget(BigDecimal estimatedDailyBudget) { this.estimatedDailyBudget = estimatedDailyBudget; }
    public BigDecimal getAccommodationPerDay() { return accommodationPerDay; }
    public void setAccommodationPerDay(BigDecimal accommodationPerDay) { this.accommodationPerDay = accommodationPerDay; }
    public BigDecimal getFoodPerDay() { return foodPerDay; }
    public void setFoodPerDay(BigDecimal foodPerDay) { this.foodPerDay = foodPerDay; }
    public BigDecimal getTransportPerDay() { return transportPerDay; }
    public void setTransportPerDay(BigDecimal transportPerDay) { this.transportPerDay = transportPerDay; }
    public BigDecimal getSightseeingPerDay() { return sightseeingPerDay; }
    public void setSightseeingPerDay(BigDecimal sightseeingPerDay) { this.sightseeingPerDay = sightseeingPerDay; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
