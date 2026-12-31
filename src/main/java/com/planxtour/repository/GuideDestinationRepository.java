package com.planxtour.repository;

import com.planxtour.entity.GuideDestination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GuideDestinationRepository extends JpaRepository<GuideDestination, Long> {
    List<GuideDestination> findByGuideId(Long guideId);
    List<GuideDestination> findByDestinationId(Long destinationId);
    Optional<GuideDestination> findByGuideIdAndDestinationId(Long guideId, Long destinationId);
    void deleteByGuideId(Long guideId);
}
