package com.planxtour.repository;

import com.planxtour.entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByGuideIdOrderByAttemptedAtDesc(Long guideId);
    List<QuizAttempt> findAllByOrderByAttemptedAtDesc();
    boolean existsByGuideIdAndDestinationIdAndPassedTrue(Long guideId, Long destinationId);
    boolean existsByGuideIdAndPassedTrue(Long guideId);
}
