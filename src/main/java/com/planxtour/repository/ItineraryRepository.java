package com.planxtour.repository;

import com.planxtour.entity.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByTripIdOrderByDayNumberAscSortOrderAsc(Long tripId);
    void deleteByTripId(Long tripId);
}
