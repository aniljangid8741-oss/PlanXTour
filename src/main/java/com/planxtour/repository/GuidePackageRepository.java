package com.planxtour.repository;

import com.planxtour.entity.GuidePackage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GuidePackageRepository extends JpaRepository<GuidePackage, Long> {
    List<GuidePackage> findByGuideIdAndActiveTrue(Long guideId);
    List<GuidePackage> findByGuideId(Long guideId);
}
