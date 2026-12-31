package com.planxtour.repository;

import com.planxtour.entity.Destination;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Long> {
    @Query("SELECT d FROM Destination d WHERE LOWER(d.name) = LOWER(:name) AND LOWER(d.stateOrUt) = LOWER(:stateOrUt)")
    Optional<Destination> findByNameIgnoreCaseAndStateOrUtIgnoreCase(@Param("name") String name, @Param("stateOrUt") String stateOrUt);

    @Query("SELECT d FROM Destination d WHERE d.active = true ORDER BY d.stateOrUt ASC, d.name ASC")
    List<Destination> findByActiveTrueOrderByStateOrUtAscNameAsc();

    @Query("SELECT d FROM Destination d WHERE LOWER(d.stateOrUt) = LOWER(:stateOrUt) AND d.active = true")
    List<Destination> findByStateOrUtIgnoreCaseAndActiveTrue(@Param("stateOrUt") String stateOrUt);

    List<Destination> findByRegionTypeAndActiveTrue(String regionType);

    @Query("SELECT DISTINCT d.stateOrUt FROM Destination d WHERE d.active = true ORDER BY d.stateOrUt")
    List<String> findDistinctStates();

    @Query("SELECT DISTINCT d.category FROM Destination d WHERE d.active = true ORDER BY d.category")
    List<String> findDistinctCategories();

    @Query("""
        SELECT d FROM Destination d
        WHERE d.active = true
          AND (:q = '' OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(d.stateOrUt) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(d.city) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(d.description) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:state = '' OR LOWER(d.stateOrUt) = LOWER(:state))
          AND (:category = '' OR LOWER(d.category) = LOWER(:category))
          AND (:regionType = '' OR UPPER(d.regionType) = UPPER(:regionType))
          AND (:maxBudget IS NULL OR d.estimatedDailyBudget <= :maxBudget)
        ORDER BY d.stateOrUt ASC, d.name ASC
        """)
    List<Destination> search(
        @Param("q") String q,
        @Param("state") String state,
        @Param("category") String category,
        @Param("regionType") String regionType,
        @Param("maxBudget") BigDecimal maxBudget
    );
}
