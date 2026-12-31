package com.planxtour.repository;

import com.planxtour.entity.Attraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AttractionRepository extends JpaRepository<Attraction, Long> {
    List<Attraction> findByDestinationIdOrderByRecommendedSlotAscNameAsc(Long destinationId);
    List<Attraction> findByDestinationId(Long destinationId);
    boolean existsByDestinationIdAndNameIgnoreCase(Long destinationId, String name);

    @Query("""
        SELECT a FROM Attraction a
        WHERE (:q = '' OR LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(a.description) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(a.destination.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(a.destination.stateOrUt) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:category = '' OR LOWER(a.category) = LOWER(:category))
          AND (:destinationId IS NULL OR a.destination.id = :destinationId)
        ORDER BY a.destination.stateOrUt ASC, a.name ASC
        """)
    List<Attraction> search(
        @Param("q") String q,
        @Param("category") String category,
        @Param("destinationId") Long destinationId
    );
}
