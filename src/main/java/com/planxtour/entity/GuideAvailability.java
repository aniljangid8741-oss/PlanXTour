package com.planxtour.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "guide_availability",
    uniqueConstraints = @UniqueConstraint(columnNames = {"guide_id", "available_date"}),
    indexes = @Index(name = "idx_guide_avail_date", columnList = "guide_id, available_date"))
public class GuideAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private GuideProfile guide;

    @Column(name = "available_date", nullable = false)
    private LocalDate availableDate;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(length = 200)
    private String notes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GuideProfile getGuide() { return guide; }
    public void setGuide(GuideProfile guide) { this.guide = guide; }
    public LocalDate getAvailableDate() { return availableDate; }
    public void setAvailableDate(LocalDate availableDate) { this.availableDate = availableDate; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
