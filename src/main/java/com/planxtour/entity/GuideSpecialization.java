package com.planxtour.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guide_specializations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"guide_id", "specialization_name"}))
public class GuideSpecialization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private GuideProfile guide;

    @Column(name = "specialization_name", nullable = false, length = 60)
    private String specializationName;

    public GuideSpecialization() {}
    public GuideSpecialization(GuideProfile guide, String specializationName) {
        this.guide = guide;
        this.specializationName = specializationName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GuideProfile getGuide() { return guide; }
    public void setGuide(GuideProfile guide) { this.guide = guide; }
    public String getSpecializationName() { return specializationName; }
    public void setSpecializationName(String specializationName) { this.specializationName = specializationName; }
}
