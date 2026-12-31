package com.planxtour.repository;

import com.planxtour.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByDestinationIdAndActiveTrueOrderByIdAsc(Long destinationId);
    List<QuizQuestion> findByDestinationIdOrderByIdAsc(Long destinationId);
    long countByDestinationIdAndActiveTrue(Long destinationId);

    @Query("SELECT DISTINCT q.destination.id FROM QuizQuestion q WHERE q.active = true")
    List<Long> findDestinationIdsWithQuizzes();
}
