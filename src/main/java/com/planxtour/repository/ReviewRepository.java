package com.planxtour.repository;

import com.planxtour.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Optional<Review> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
    List<Review> findByGuideIdAndVisibleTrueOrderByCreatedAtDesc(Long guideId);
    List<Review> findByDestinationIdAndVisibleTrueOrderByCreatedAtDesc(Long destinationId);
    List<Review> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    List<Review> findAllByOrderByCreatedAtDesc();
}
