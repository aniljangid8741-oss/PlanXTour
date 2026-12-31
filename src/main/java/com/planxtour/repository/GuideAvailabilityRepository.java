package com.planxtour.repository;

import com.planxtour.entity.GuideAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GuideAvailabilityRepository extends JpaRepository<GuideAvailability, Long> {
    List<GuideAvailability> findByGuideIdAndAvailableDateBetweenOrderByAvailableDateAsc(Long guideId, LocalDate start, LocalDate end);
    List<GuideAvailability> findByGuideIdOrderByAvailableDateAsc(Long guideId);
    Optional<GuideAvailability> findByGuideIdAndAvailableDate(Long guideId, LocalDate availableDate);
    boolean existsByGuideIdAndAvailableDateBetweenAndAvailableFalse(Long guideId, LocalDate start, LocalDate end);
}
