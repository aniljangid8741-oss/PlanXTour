package com.planxtour.repository;

import com.planxtour.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    List<Booking> findByGuideIdOrderByCreatedAtDesc(Long guideId);
    List<Booking> findByGuideIdAndStatusOrderByStartDateAsc(Long guideId, String status);
    List<Booking> findAllByOrderByCreatedAtDesc();
    long countByStatus(String status);

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.guide.id = :guideId
          AND b.status IN ('ACCEPTED')
          AND b.startDate <= :endDate
          AND b.endDate >= :startDate
          AND (:excludeBookingId IS NULL OR b.id <> :excludeBookingId)
        """)
    boolean hasOverlappingAcceptedBooking(
        @Param("guideId") Long guideId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("excludeBookingId") Long excludeBookingId
    );

    @Query("""
        SELECT b FROM Booking b
        WHERE b.guide.id = :guideId
          AND b.status IN ('ACCEPTED', 'COMPLETED')
          AND b.endDate >= :fromDate
        ORDER BY b.startDate ASC
        """)
    List<Booking> findBookedDatesForGuide(@Param("guideId") Long guideId, @Param("fromDate") LocalDate fromDate);
}
