package com.planxtour.repository;

import com.planxtour.entity.GuideLanguage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GuideLanguageRepository extends JpaRepository<GuideLanguage, Long> {
    List<GuideLanguage> findByGuideId(Long guideId);
    void deleteByGuideId(Long guideId);
}
