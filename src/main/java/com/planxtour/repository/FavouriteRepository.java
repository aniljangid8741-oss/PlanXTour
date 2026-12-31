package com.planxtour.repository;

import com.planxtour.entity.Favourite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FavouriteRepository extends JpaRepository<Favourite, Long> {
    List<Favourite> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    Optional<Favourite> findByTouristIdAndDestinationId(Long touristId, Long destinationId);
    boolean existsByTouristIdAndDestinationId(Long touristId, Long destinationId);
    void deleteByTouristIdAndDestinationId(Long touristId, Long destinationId);
}
