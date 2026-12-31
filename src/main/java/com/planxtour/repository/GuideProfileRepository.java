package com.planxtour.repository;

import com.planxtour.entity.GuideProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GuideProfileRepository extends JpaRepository<GuideProfile, Long> {
    Optional<GuideProfile> findByUserId(Long userId);
    List<GuideProfile> findByApprovalStatusOrderByAverageRatingDesc(String approvalStatus);
    List<GuideProfile> findByApprovalStatus(String approvalStatus);
    long countByApprovalStatus(String approvalStatus);
}
