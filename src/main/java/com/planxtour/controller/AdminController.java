package com.planxtour.controller;

import com.planxtour.dto.Dtos.*;
import com.planxtour.entity.*;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import com.planxtour.service.GuideMapperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepo;
    private final GuideProfileRepository guideRepo;
    private final DestinationRepository destRepo;
    private final AttractionRepository attrRepo;
    private final QuizQuestionRepository quizQRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;
    private final ComplaintRepository complaintRepo;
    private final GuideMapperService guideMapper;

    public AdminController(
        UserRepository userRepo, GuideProfileRepository guideRepo,
        DestinationRepository destRepo, AttractionRepository attrRepo,
        QuizQuestionRepository quizQRepo, QuizAttemptRepository quizAttemptRepo,
        BookingRepository bookingRepo, ReviewRepository reviewRepo,
        ComplaintRepository complaintRepo, GuideMapperService guideMapper
    ) {
        this.userRepo = userRepo; this.guideRepo = guideRepo;
        this.destRepo = destRepo; this.attrRepo = attrRepo;
        this.quizQRepo = quizQRepo; this.quizAttemptRepo = quizAttemptRepo;
        this.bookingRepo = bookingRepo; this.reviewRepo = reviewRepo;
        this.complaintRepo = complaintRepo; this.guideMapper = guideMapper;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        long statesCount = destRepo.findAll().stream().filter(d -> "STATE".equals(d.getRegionType())).map(Destination::getStateOrUt).distinct().count();
        long utCount = destRepo.findAll().stream().filter(d -> "UT".equals(d.getRegionType())).map(Destination::getStateOrUt).distinct().count();
        Map<String, Object> stats = new java.util.LinkedHashMap<>();
        stats.put("tourists", userRepo.countByRoleName("ROLE_TOURIST"));
        stats.put("guidesTotal", guideRepo.count());
        stats.put("guidesPending", guideRepo.countByApprovalStatus("PENDING"));
        stats.put("guidesApproved", guideRepo.countByApprovalStatus("APPROVED"));
        stats.put("statesCovered", statesCount);
        stats.put("utsCovered", utCount);
        stats.put("destinations", destRepo.count());
        stats.put("attractions", attrRepo.count());
        stats.put("quizQuestions", quizQRepo.count());
        stats.put("quizAttempts", quizAttemptRepo.count());
        stats.put("bookingsTotal", bookingRepo.count());
        stats.put("bookingsCompleted", bookingRepo.countByStatus("COMPLETED"));
        stats.put("openComplaints", complaintRepo.countByStatus("OPEN"));
        stats.put("reviewsTotal", reviewRepo.count());
        return Map.of("stats", stats);
    }

    // ===== Tourists =====
    @GetMapping("/tourists")
    public List<User> listTourists() {
        return userRepo.findByRoleName("ROLE_TOURIST");
    }

    @PatchMapping("/users/{id}/toggle-active")
    public User toggleUserActive(@PathVariable Long id) {
        User u = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        u.setActive(!u.isActive());
        return userRepo.save(u);
    }

    // ===== Guides & Identity Verification =====
    @GetMapping("/guides")
    public List<GuideCardDto> listGuides() {
        return guideRepo.findAll().stream().map(g -> guideMapper.toDto(g, true)).toList();
    }

    @PutMapping("/guides/{id}/review")
    public GuideCardDto reviewGuide(@PathVariable Long id, @Valid @RequestBody AdminGuideDecisionRequest req) {
        GuideProfile g = guideRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Guide not found."));
        if (req.identityVerified() != null) g.setIdentityVerified(req.identityVerified());
        if (req.approvalStatus() != null) g.setApprovalStatus(req.approvalStatus());
        if (req.adminRemarks() != null) g.setAdminRemarks(req.adminRemarks());
        guideRepo.save(g);
        return guideMapper.toDto(g, true);
    }

    // ===== Destinations =====
    @GetMapping("/destinations")
    public List<Destination> listDestinations() {
        return destRepo.findAll();
    }

    @PostMapping("/destinations")
    public ResponseEntity<Destination> createDestination(@Valid @RequestBody DestinationRequest req) {
        Destination d = new Destination();
        applyDest(d, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(destRepo.save(d));
    }

    @PutMapping("/destinations/{id}")
    public Destination updateDestination(@PathVariable Long id, @Valid @RequestBody DestinationRequest req) {
        Destination d = destRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
        applyDest(d, req);
        return destRepo.save(d);
    }

    @DeleteMapping("/destinations/{id}")
    public Map<String, String> deleteDestination(@PathVariable Long id) {
        destRepo.deleteById(id);
        return Map.of("message", "Destination deleted.");
    }

    // ===== Attractions =====
    @GetMapping("/attractions")
    public List<Attraction> listAttractions(@RequestParam(required = false) Long destinationId) {
        return destinationId != null ? attrRepo.findByDestinationId(destinationId) : attrRepo.findAll();
    }

    @PostMapping("/attractions")
    public ResponseEntity<Attraction> createAttraction(@Valid @RequestBody AttractionRequest req) {
        Attraction a = new Attraction();
        applyAttr(a, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(attrRepo.save(a));
    }

    @PutMapping("/attractions/{id}")
    public Attraction updateAttraction(@PathVariable Long id, @Valid @RequestBody AttractionRequest req) {
        Attraction a = attrRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attraction not found."));
        applyAttr(a, req);
        return attrRepo.save(a);
    }

    @DeleteMapping("/attractions/{id}")
    public Map<String, String> deleteAttraction(@PathVariable Long id) {
        attrRepo.deleteById(id);
        return Map.of("message", "Attraction deleted.");
    }

    // ===== Quizzes =====
    @GetMapping("/quizzes/questions")
    public List<QuizQuestion> listQuestions(@RequestParam(required = false) Long destinationId) {
        return destinationId != null ? quizQRepo.findByDestinationIdOrderByIdAsc(destinationId) : quizQRepo.findAll();
    }

    @PostMapping("/quizzes/questions")
    public ResponseEntity<QuizQuestion> createQuestion(@Valid @RequestBody QuizQuestionRequest req) {
        Destination d = destRepo.findById(req.destinationId()).orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
        QuizQuestion q = new QuizQuestion();
        q.setDestination(d);
        q.setQuestionText(req.questionText().trim());
        q.setOptionA(req.optionA().trim());
        q.setOptionB(req.optionB().trim());
        q.setOptionC(req.optionC().trim());
        q.setOptionD(req.optionD().trim());
        q.setCorrectOption(req.correctOption().toUpperCase());
        q.setActive(true);
        return ResponseEntity.status(HttpStatus.CREATED).body(quizQRepo.save(q));
    }

    @DeleteMapping("/quizzes/questions/{id}")
    public Map<String, String> deleteQuestion(@PathVariable Long id) {
        quizQRepo.deleteById(id);
        return Map.of("message", "Quiz question deleted.");
    }

    @GetMapping("/quizzes/attempts")
    public List<QuizAttempt> listAttempts() {
        return quizAttemptRepo.findAllByOrderByAttemptedAtDesc();
    }

    // ===== Bookings, Complaints, Reviews =====
    @GetMapping("/bookings")
    public List<Booking> listBookings() {
        return bookingRepo.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/complaints")
    public List<Complaint> listComplaints() {
        return complaintRepo.findAllByOrderByCreatedAtDesc();
    }

    @PutMapping("/complaints/{id}")
    public Complaint resolveComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintResolveRequest req) {
        Complaint c = complaintRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        c.setStatus(req.status());
        c.setAdminResolution(req.adminResolution());
        return complaintRepo.save(c);
    }

    @GetMapping("/reviews")
    public List<Review> listReviews() {
        return reviewRepo.findAllByOrderByCreatedAtDesc();
    }

    @PatchMapping("/reviews/{id}/toggle-visibility")
    public Review toggleReviewVisibility(@PathVariable Long id) {
        Review r = reviewRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review not found."));
        r.setVisible(!r.isVisible());
        r = reviewRepo.save(r);

        GuideProfile g = r.getGuide();
        List<Review> vis = reviewRepo.findByGuideIdAndVisibleTrueOrderByCreatedAtDesc(g.getId());
        double avg = vis.stream().mapToInt(Review::getRating).average().orElse(0.0);
        g.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        g.setTotalReviews(vis.size());
        guideRepo.save(g);
        return r;
    }

    private void applyDest(Destination d, DestinationRequest req) {
        d.setName(req.name().trim());
        d.setStateOrUt(req.stateOrUt().trim());
        d.setRegionType(req.regionType());
        d.setCity(req.city().trim());
        d.setCategory(req.category().trim().toUpperCase());
        d.setDescription(req.description().trim());
        d.setLatitude(req.latitude());
        d.setLongitude(req.longitude());
        d.setBestSeason(req.bestSeason().trim());
        d.setAccommodationPerDay(req.accommodationPerDay());
        d.setFoodPerDay(req.foodPerDay());
        d.setTransportPerDay(req.transportPerDay());
        d.setSightseeingPerDay(req.sightseeingPerDay());
        d.setEstimatedDailyBudget(
            req.accommodationPerDay().add(req.foodPerDay()).add(req.transportPerDay()).add(req.sightseeingPerDay())
        );
        if (req.imageUrl() != null && !req.imageUrl().isBlank()) d.setImageUrl(req.imageUrl());
        else if (d.getImageUrl() == null) d.setImageUrl("/images/nature.jpg");
        d.setActive(true);
    }

    private void applyAttr(Attraction a, AttractionRequest req) {
        Destination d = destRepo.findById(req.destinationId()).orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
        a.setDestination(d);
        a.setName(req.name().trim());
        a.setCategory(req.category().trim());
        a.setDescription(req.description().trim());
        a.setLatitude(req.latitude());
        a.setLongitude(req.longitude());
        a.setEntryFee(req.entryFee());
        a.setVisitDurationHours(req.visitDurationHours());
        a.setRecommendedSlot(req.recommendedSlot().toUpperCase());
    }
}
