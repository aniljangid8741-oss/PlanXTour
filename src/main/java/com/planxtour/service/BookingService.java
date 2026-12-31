package com.planxtour.service;

import com.planxtour.dto.Dtos.BookingCreateRequest;
import com.planxtour.dto.Dtos.BookingDecisionRequest;
import com.planxtour.entity.*;
import com.planxtour.exception.BadRequestException;
import com.planxtour.exception.ConflictException;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final GuideProfileRepository guideProfileRepository;
    private final DestinationRepository destinationRepository;
    private final GuidePackageRepository guidePackageRepository;
    private final GuideAvailabilityRepository availabilityRepository;

    public BookingService(
        BookingRepository bookingRepository,
        GuideProfileRepository guideProfileRepository,
        DestinationRepository destinationRepository,
        GuidePackageRepository guidePackageRepository,
        GuideAvailabilityRepository availabilityRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.guideProfileRepository = guideProfileRepository;
        this.destinationRepository = destinationRepository;
        this.guidePackageRepository = guidePackageRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional
    public Booking createBooking(User tourist, BookingCreateRequest req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new BadRequestException("End date cannot be earlier than start date.");
        }
        if (req.startDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking start date cannot be in the past.");
        }

        GuideProfile guide = guideProfileRepository.findById(req.guideId())
            .orElseThrow(() -> new ResourceNotFoundException("Guide not found."));
        if (!"APPROVED".equalsIgnoreCase(guide.getApprovalStatus())) {
            throw new BadRequestException("This guide is not yet approved for bookings.");
        }

        Destination destination = destinationRepository.findById(req.destinationId())
            .orElseThrow(() -> new ResourceNotFoundException("Destination not found."));

        // Prevent booking on dates marked unavailable by the guide
        if (availabilityRepository.existsByGuideIdAndAvailableDateBetweenAndAvailableFalse(
                guide.getId(), req.startDate(), req.endDate())) {
            throw new ConflictException("The selected guide has marked one or more dates in this range as unavailable.");
        }

        // Prevent double booking against existing ACCEPTED bookings
        if (bookingRepository.hasOverlappingAcceptedBooking(guide.getId(), req.startDate(), req.endDate(), null)) {
            throw new ConflictException("Double booking prevented: this guide already has an accepted tour overlapping those dates.");
        }

        GuidePackage pkg = null;
        if (req.packageId() != null) {
            pkg = guidePackageRepository.findById(req.packageId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected package not found."));
            if (!pkg.getGuide().getId().equals(guide.getId())) {
                throw new BadRequestException("Selected package does not belong to this guide.");
            }
        }

        long days = ChronoUnit.DAYS.between(req.startDate(), req.endDate()) + 1;
        BigDecimal estimatedCharge;
        if (pkg != null) {
            estimatedCharge = pkg.getIndicativeCharge();
        } else {
            estimatedCharge = switch (req.rateType()) {
                case "HOURLY" -> {
                    int hrs = req.hoursRequested() != null && req.hoursRequested() > 0 ? req.hoursRequested() : 4;
                    yield guide.getHourlyRate().multiply(BigDecimal.valueOf(hrs));
                }
                case "HALF_DAY" -> guide.getHalfDayRate().multiply(BigDecimal.valueOf(days));
                default -> guide.getDailyRate().multiply(BigDecimal.valueOf(days));
            };
        }

        Booking b = new Booking();
        b.setBookingReference("PXT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        b.setTourist(tourist);
        b.setGuide(guide);
        b.setDestination(destination);
        b.setGuidePackage(pkg);
        b.setStartDate(req.startDate());
        b.setEndDate(req.endDate());
        b.setRateType(req.rateType());
        b.setHoursRequested(req.hoursRequested());
        b.setGroupSize(req.groupSize());
        b.setEstimatedGuideCharge(estimatedCharge);
        b.setSpecialNotes(req.specialNotes());
        b.setStatus("PENDING");
        return bookingRepository.save(b);
    }

    @Transactional
    public Booking guideDecide(GuideProfile guide, Long bookingId, BookingDecisionRequest req) {
        Booking b = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getGuide().getId().equals(guide.getId())) {
            throw new AccessDeniedException("You can only respond to your own booking requests.");
        }
        if (!"PENDING".equals(b.getStatus())) {
            throw new BadRequestException("Only PENDING bookings can be accepted or rejected.");
        }

        if ("ACCEPTED".equals(req.status())) {
            // Re-check double booking atomically at acceptance time!
            if (bookingRepository.hasOverlappingAcceptedBooking(
                    guide.getId(), b.getStartDate(), b.getEndDate(), b.getId())) {
                throw new ConflictException("Cannot accept: another booking is already accepted for overlapping dates.");
            }
        }

        b.setStatus(req.status());
        b.setGuideResponseNote(req.guideResponseNote());
        return bookingRepository.save(b);
    }

    @Transactional
    public Booking touristCancel(User tourist, Long bookingId) {
        Booking b = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getTourist().getId().equals(tourist.getId())) {
            throw new AccessDeniedException("You can only cancel your own bookings.");
        }
        if (!"PENDING".equals(b.getStatus()) && !"ACCEPTED".equals(b.getStatus())) {
            throw new BadRequestException("Only PENDING or ACCEPTED bookings can be cancelled.");
        }
        b.setStatus("CANCELLED");
        return bookingRepository.save(b);
    }

    @Transactional
    public Booking confirmComplete(User actor, Long bookingId, boolean isGuide) {
        Booking b = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        if (isGuide) {
            if (!b.getGuide().getUser().getId().equals(actor.getId())) {
                throw new AccessDeniedException("Not your booking.");
            }
            b.setGuideConfirmedComplete(true);
        } else {
            if (!b.getTourist().getId().equals(actor.getId())) {
                throw new AccessDeniedException("Not your booking.");
            }
            b.setTouristConfirmedComplete(true);
        }

        if (!"ACCEPTED".equals(b.getStatus()) && !"COMPLETED".equals(b.getStatus())) {
            throw new BadRequestException("Only ACCEPTED bookings can be marked as completed.");
        }

        if (b.isTouristConfirmedComplete() && b.isGuideConfirmedComplete() && !"COMPLETED".equals(b.getStatus())) {
            b.setStatus("COMPLETED");
            GuideProfile g = b.getGuide();
            g.setCompletedTours(g.getCompletedTours() + 1);
            guideProfileRepository.save(g);
        }
        return bookingRepository.save(b);
    }
}
