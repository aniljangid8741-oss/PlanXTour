package com.planxtour.repository;

import com.planxtour.entity.GuideSpecialization;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GuideSpecializationRepository extends JpaRepository<GuideSpecialization, Long> {
    List<GuideSpecialization> findByGuideId(Long guideId);
    void deleteByGuideId(Long guideId);
}
