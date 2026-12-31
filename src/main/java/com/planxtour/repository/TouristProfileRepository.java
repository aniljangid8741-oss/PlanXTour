package com.planxtour.repository;

import com.planxtour.entity.TouristProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TouristProfileRepository extends JpaRepository<TouristProfile, Long> {
    Optional<TouristProfile> findByUserId(Long userId);
}
