package com.planxtour.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guide_destinations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"guide_id", "destination_id"}))
public class GuideDestination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "guide_id", nullable = false)
    private GuideProfile guide;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "destination_id", nullable = false)
    private Destination destination;

    @Column(name = "quiz_passed", nullable = false)
    private boolean quizPassed = false;

    public GuideDestination() {}
    public GuideDestination(GuideProfile guide, Destination destination, boolean quizPassed) {
        this.guide = guide;
        this.destination = destination;
        this.quizPassed = quizPassed;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public GuideProfile getGuide() { return guide; }
    public void setGuide(GuideProfile guide) { this.guide = guide; }
    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
    public boolean isQuizPassed() { return quizPassed; }
    public void setQuizPassed(boolean quizPassed) { this.quizPassed = quizPassed; }
}
