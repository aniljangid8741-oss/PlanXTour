package com.planxtour.controller;

import com.planxtour.dto.Dtos.*;
import com.planxtour.entity.*;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import com.planxtour.service.BudgetAndItineraryService;
import com.planxtour.service.GuideMapperService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final DestinationRepository destRepo;
    private final AttractionRepository attrRepo;
    private final GuideProfileRepository guideRepo;
    private final GuideDestinationRepository guideDestRepo;
    private final GuidePackageRepository guidePkgRepo;
    private final GuideAvailabilityRepository availRepo;
    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;
    private final QuizQuestionRepository quizQRepo;
    private final GuideMapperService guideMapper;
    private final BudgetAndItineraryService budgetService;

    public PublicController(
        DestinationRepository destRepo, AttractionRepository attrRepo,
        GuideProfileRepository guideRepo, GuideDestinationRepository guideDestRepo,
        GuidePackageRepository guidePkgRepo, GuideAvailabilityRepository availRepo,
        BookingRepository bookingRepo, ReviewRepository reviewRepo,
        QuizQuestionRepository quizQRepo, GuideMapperService guideMapper,
        BudgetAndItineraryService budgetService
    ) {
        this.destRepo = destRepo; this.attrRepo = attrRepo;
        this.guideRepo = guideRepo; this.guideDestRepo = guideDestRepo;
        this.guidePkgRepo = guidePkgRepo; this.availRepo = availRepo;
        this.bookingRepo = bookingRepo; this.reviewRepo = reviewRepo;
        this.quizQRepo = quizQRepo; this.guideMapper = guideMapper;
        this.budgetService = budgetService;
    }

    @GetMapping("/stats")
    public Map<String, Object> publicStats() {
        long statesCount = destRepo.findByActiveTrueOrderByStateOrUtAscNameAsc().stream()
            .filter(d -> "STATE".equals(d.getRegionType())).map(Destination::getStateOrUt).distinct().count();
        long utCount = destRepo.findByActiveTrueOrderByStateOrUtAscNameAsc().stream()
            .filter(d -> "UT".equals(d.getRegionType())).map(Destination::getStateOrUt).distinct().count();
        return Map.of(
            "states", statesCount,
            "unionTerritories", utCount,
            "destinations", destRepo.count(),
            "attractions", attrRepo.count(),
            "approvedGuides", guideRepo.countByApprovalStatus("APPROVED"),
            "quizzesAvailable", quizQRepo.findDestinationIdsWithQuizzes().size()
        );
    }

    @GetMapping("/facets")
    public Map<String, Object> facets() {
        return Map.of(
            "states", destRepo.findDistinctStates(),
            "categories", destRepo.findDistinctCategories(),
            "quizDestinationIds", quizQRepo.findDestinationIdsWithQuizzes()
        );
    }

    @GetMapping("/destinations")
    public List<Destination> searchDestinations(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String state,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) String regionType,
        @RequestParam(required = false) BigDecimal maxBudget
    ) {
        return destRepo.search(nonNull(q), nonNull(state), nonNull(category), nonNull(regionType), maxBudget);
    }

    @GetMapping("/destinations/{id}")
    public Map<String, Object> destinationDetail(@PathVariable Long id) {
        Destination dest = destRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
        List<Attraction> attractions = attrRepo.findByDestinationIdOrderByRecommendedSlotAscNameAsc(id);
        List<GuideCardDto> guides = guideDestRepo.findByDestinationId(id).stream()
            .map(GuideDestination::getGuide)
            .filter(g -> "APPROVED".equals(g.getApprovalStatus()))
            .distinct()
            .map(g -> guideMapper.toDto(g, false))
            .toList();
        List<Review> reviews = reviewRepo.findByDestinationIdAndVisibleTrueOrderByCreatedAtDesc(id);
        boolean hasQuiz = quizQRepo.countByDestinationIdAndActiveTrue(id) > 0;
        return Map.of(
            "destination", dest,
            "attractions", attractions,
            "guides", guides,
            "reviews", reviews,
            "hasQuiz", hasQuiz
        );
    }

    @GetMapping("/attractions")
    public List<Attraction> searchAttractions(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) Long destinationId
    ) {
        return attrRepo.search(nonNull(q), nonNull(category), destinationId);
    }

    @GetMapping("/guides")
    public List<GuideCardDto> findGuides(
        @RequestParam(required = false) Long destinationId,
        @RequestParam(required = false) String language,
        @RequestParam(required = false) String specialization,
        @RequestParam(required = false) BigDecimal maxDailyRate,
        @RequestParam(required = false) BigDecimal minRating,
        @RequestParam(required = false) String q
    ) {
        String lang = blankToNull(language);
        String spec = blankToNull(specialization);
        String query = blankToNull(q);

        return guideRepo.findByApprovalStatusOrderByAverageRatingDesc("APPROVED").stream()
            .map(g -> guideMapper.toDto(g, false))
            .filter(g -> destinationId == null || g.destinationIds().contains(destinationId))
            .filter(g -> lang == null || g.languages().stream().anyMatch(l -> l.equalsIgnoreCase(lang)))
            .filter(g -> spec == null || g.specializations().stream().anyMatch(s -> s.toLowerCase().contains(spec.toLowerCase())))
            .filter(g -> maxDailyRate == null || g.dailyRate().compareTo(maxDailyRate) <= 0)
            .filter(g -> minRating == null || g.averageRating().compareTo(minRating) >= 0)
            .filter(g -> query == null
                || g.fullName().toLowerCase().contains(query.toLowerCase())
                || (g.serviceCity() != null && g.serviceCity().toLowerCase().contains(query.toLowerCase()))
                || g.destinations().stream().anyMatch(d -> d.toLowerCase().contains(query.toLowerCase())))
            .toList();
    }

    @GetMapping("/guides/{id}")
    public Map<String, Object> guideDetail(@PathVariable Long id) {
        GuideProfile g = guideRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Guide not found."));
        if (!"APPROVED".equals(g.getApprovalStatus())) {
            throw new ResourceNotFoundException("Guide profile is not publicly available.");
        }
        List<GuidePackage> pkgs = guidePkgRepo.findByGuideIdAndActiveTrue(id);
        List<Review> reviews = reviewRepo.findByGuideIdAndVisibleTrueOrderByCreatedAtDesc(id);
        List<GuideAvailability> blocked = availRepo.findByGuideIdOrderByAvailableDateAsc(id).stream()
            .filter(a -> !a.isAvailable()).toList();
        List<Map<String, Object>> bookedRanges = bookingRepo.findBookedDatesForGuide(id, LocalDate.now()).stream()
            .map(b -> Map.<String, Object>of("startDate", b.getStartDate(), "endDate", b.getEndDate(), "status", b.getStatus()))
            .toList();
        return Map.of(
            "guide", guideMapper.toDto(g, false),
            "packages", pkgs,
            "reviews", reviews,
            "unavailableDates", blocked.stream().map(GuideAvailability::getAvailableDate).toList(),
            "bookedRanges", bookedRanges
        );
    }

    @GetMapping("/guides/{id}/availability")
    public Map<String, Object> checkAvailability(
        @PathVariable Long id,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        boolean blocked = availRepo.existsByGuideIdAndAvailableDateBetweenAndAvailableFalse(id, startDate, endDate);
        boolean booked = bookingRepo.hasOverlappingAcceptedBooking(id, startDate, endDate, null);
        return Map.of(
            "guideId", id,
            "startDate", startDate,
            "endDate", endDate,
            "available", !blocked && !booked,
            "reason", blocked ? "Guide marked dates unavailable" : (booked ? "Guide already booked on overlapping dates" : "Available for booking request")
        );
    }

    @GetMapping("/map-data")
    public Map<String, Object> mapData(@RequestParam(required = false) Long destinationId) {
        List<Destination> dests = destinationId != null
            ? destRepo.findById(destinationId).map(List::of).orElse(List.of())
            : destRepo.findByActiveTrueOrderByStateOrUtAscNameAsc();
        List<Attraction> attrs = destinationId != null
            ? attrRepo.findByDestinationId(destinationId)
            : attrRepo.findAll();
        // Public guide service areas expose ONLY city-level approximate base coords + service radius (never private live GPS!)
        List<GuideCardDto> guides = guideRepo.findByApprovalStatusOrderByAverageRatingDesc("APPROVED").stream()
            .filter(g -> g.getBaseLatitude() != null && g.getBaseLongitude() != null)
            .map(g -> guideMapper.toDto(g, false))
            .filter(g -> destinationId == null || g.destinationIds().contains(destinationId))
            .toList();
        return Map.of("destinations", dests, "attractions", attrs, "guideAreas", guides);
    }

    @PostMapping("/budget/calculate")
    public BudgetResponse calculateBudget(@Valid @RequestBody BudgetRequest req) {
        return budgetService.calculateBudget(req);
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private String nonNull(String s) {
        return s == null ? "" : s.trim();
    }
}
