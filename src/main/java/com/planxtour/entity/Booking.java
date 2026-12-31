package com.planxtour.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings", indexes = {
    @Index(name = "idx_bookings_tourist", columnList = "tourist_id"),
    @Index(name = "idx_bookings_guide_dates", columnList = "guide_id, start_date, end_date, status")
})
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 30)
    private String bookingReference;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "tourist_id", nullable = false)
    private User tourist;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private GuideProfile guide;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "package_id")
    private GuidePackage guidePackage;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "rate_type", nullable = false, length = 20)
    private String rateType; // HOURLY, HALF_DAY, FULL_DAY

    @Column(name = "hours_requested")
    private Integer hoursRequested;

    @Column(name = "group_size", nullable = false)
    private int groupSize = 1;

    @Column(name = "estimated_guide_charge", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedGuideCharge = BigDecimal.ZERO;

    @Column(name = "special_notes", columnDefinition = "TEXT")
    private String specialNotes;

    @Column(nullable = false, length = 20)
    private String status = "PENDING"; // PENDING, ACCEPTED, REJECTED, CANCELLED, COMPLETED

    @Column(name = "tourist_confirmed_complete", nullable = false)
    private boolean touristConfirmedComplete = false;

    @Column(name = "guide_confirmed_complete", nullable = false)
    private boolean guideConfirmedComplete = false;

    @Column(name = "guide_response_note", columnDefinition = "TEXT")
    private String guideResponseNote;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBookingReference() { return bookingReference; }
    public void setBookingReference(String bookingReference) { this.bookingReference = bookingReference; }
    public User getTourist() { return tourist; }
    public void setTourist(User tourist) { this.tourist = tourist; }
    public GuideProfile getGuide() { return guide; }
    public void setGuide(GuideProfile guide) { this.guide = guide; }
    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
    public GuidePackage getGuidePackage() { return guidePackage; }
    public void setGuidePackage(GuidePackage guidePackage) { this.guidePackage = guidePackage; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public String getRateType() { return rateType; }
    public void setRateType(String rateType) { this.rateType = rateType; }
    public Integer getHoursRequested() { return hoursRequested; }
    public void setHoursRequested(Integer hoursRequested) { this.hoursRequested = hoursRequested; }
    public int getGroupSize() { return groupSize; }
    public void setGroupSize(int groupSize) { this.groupSize = groupSize; }
    public BigDecimal getEstimatedGuideCharge() { return estimatedGuideCharge; }
    public void setEstimatedGuideCharge(BigDecimal estimatedGuideCharge) { this.estimatedGuideCharge = estimatedGuideCharge; }
    public String getSpecialNotes() { return specialNotes; }
    public void setSpecialNotes(String specialNotes) { this.specialNotes = specialNotes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isTouristConfirmedComplete() { return touristConfirmedComplete; }
    public void setTouristConfirmedComplete(boolean touristConfirmedComplete) { this.touristConfirmedComplete = touristConfirmedComplete; }
    public boolean isGuideConfirmedComplete() { return guideConfirmedComplete; }
    public void setGuideConfirmedComplete(boolean guideConfirmedComplete) { this.guideConfirmedComplete = guideConfirmedComplete; }
    public String getGuideResponseNote() { return guideResponseNote; }
    public void setGuideResponseNote(String guideResponseNote) { this.guideResponseNote = guideResponseNote; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
