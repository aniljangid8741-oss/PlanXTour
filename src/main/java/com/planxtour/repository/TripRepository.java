package com.planxtour.repository;

import com.planxtour.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByTouristIdOrderByCreatedAtDesc(Long touristId);
}
