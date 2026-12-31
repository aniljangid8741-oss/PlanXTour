package com.planxtour.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "trips", indexes = @Index(name = "idx_trips_tourist", columnList = "tourist_id"))
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "tourist_id", nullable = false)
    private User tourist;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(nullable = false, length = 140)
    private String title;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "num_tourists", nullable = false)
    private int numTourists = 1;

    @Column(name = "accommodation_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal accommodationTotal = BigDecimal.ZERO;

    @Column(name = "food_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal foodTotal = BigDecimal.ZERO;

    @Column(name = "transport_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal transportTotal = BigDecimal.ZERO;

    @Column(name = "sightseeing_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal sightseeingTotal = BigDecimal.ZERO;

    @Column(name = "guide_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal guideTotal = BigDecimal.ZERO;

    @Column(name = "total_estimated_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalEstimatedCost = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getTourist() { return tourist; }
    public void setTourist(User tourist) { this.tourist = tourist; }
    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getNumTourists() { return numTourists; }
    public void setNumTourists(int numTourists) { this.numTourists = numTourists; }
    public BigDecimal getAccommodationTotal() { return accommodationTotal; }
    public void setAccommodationTotal(BigDecimal accommodationTotal) { this.accommodationTotal = accommodationTotal; }
    public BigDecimal getFoodTotal() { return foodTotal; }
    public void setFoodTotal(BigDecimal foodTotal) { this.foodTotal = foodTotal; }
    public BigDecimal getTransportTotal() { return transportTotal; }
    public void setTransportTotal(BigDecimal transportTotal) { this.transportTotal = transportTotal; }
    public BigDecimal getSightseeingTotal() { return sightseeingTotal; }
    public void setSightseeingTotal(BigDecimal sightseeingTotal) { this.sightseeingTotal = sightseeingTotal; }
    public BigDecimal getGuideTotal() { return guideTotal; }
    public void setGuideTotal(BigDecimal guideTotal) { this.guideTotal = guideTotal; }
    public BigDecimal getTotalEstimatedCost() { return totalEstimatedCost; }
    public void setTotalEstimatedCost(BigDecimal totalEstimatedCost) { this.totalEstimatedCost = totalEstimatedCost; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
