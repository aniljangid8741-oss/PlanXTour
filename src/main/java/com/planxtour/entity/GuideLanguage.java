package com.planxtour.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guide_languages",
    uniqueConstraints = @UniqueConstraint(columnNames = {"guide_id", "language_name"}))
public class GuideLanguage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private GuideProfile guide;

    @Column(name = "language_name", nullable = false, length = 50)
    private String languageName;

    public GuideLanguage() {}
    public GuideLanguage(GuideProfile guide, String languageName) {
        this.guide = guide;
        this.languageName = languageName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GuideProfile getGuide() { return guide; }
    public void setGuide(GuideProfile guide) { this.guide = guide; }
    public String getLanguageName() { return languageName; }
    public void setLanguageName(String languageName) { this.languageName = languageName; }
}
