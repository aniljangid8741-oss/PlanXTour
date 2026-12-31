package com.planxtour.controller;

import com.planxtour.dto.Dtos.*;
import com.planxtour.entity.*;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import com.planxtour.security.CurrentUserProvider;
import com.planxtour.service.BookingService;
import com.planxtour.service.FileStorageService;
import com.planxtour.service.GuideMapperService;
import com.planxtour.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/guide")
public class GuideController {

    private final CurrentUserProvider currentUserProvider;
    private final UserRepository userRepo;
    private final GuideProfileRepository guideRepo;
    private final DestinationRepository destRepo;
    private final GuideDestinationRepository guideDestRepo;
    private final GuideLanguageRepository guideLangRepo;
    private final GuideSpecializationRepository guideSpecRepo;
    private final GuideAvailabilityRepository availRepo;
    private final GuidePackageRepository pkgRepo;
    private final QuizQuestionRepository quizQRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final BookingRepository bookingRepo;
    private final BookingService bookingService;
    private final QuizService quizService;
    private final FileStorageService fileStorageService;
    private final GuideMapperService guideMapper;

    public GuideController(
        CurrentUserProvider currentUserProvider, UserRepository userRepo,
        GuideProfileRepository guideRepo, DestinationRepository destRepo,
        GuideDestinationRepository guideDestRepo, GuideLanguageRepository guideLangRepo,
        GuideSpecializationRepository guideSpecRepo, GuideAvailabilityRepository availRepo,
        GuidePackageRepository pkgRepo, QuizQuestionRepository quizQRepo,
        QuizAttemptRepository quizAttemptRepo, BookingRepository bookingRepo,
        BookingService bookingService, QuizService quizService,
        FileStorageService fileStorageService, GuideMapperService guideMapper
    ) {
        this.currentUserProvider = currentUserProvider; this.userRepo = userRepo;
        this.guideRepo = guideRepo; this.destRepo = destRepo;
        this.guideDestRepo = guideDestRepo; this.guideLangRepo = guideLangRepo;
        this.guideSpecRepo = guideSpecRepo; this.availRepo = availRepo;
        this.pkgRepo = pkgRepo; this.quizQRepo = quizQRepo;
        this.quizAttemptRepo = quizAttemptRepo; this.bookingRepo = bookingRepo;
        this.bookingService = bookingService; this.quizService = quizService;
        this.fileStorageService = fileStorageService; this.guideMapper = guideMapper;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        GuideProfile g = requireGuide();
        List<Booking> all = bookingRepo.findByGuideIdOrderByCreatedAtDesc(g.getId());
        long pending = all.stream().filter(b -> "PENDING".equals(b.getStatus())).count();
        long upcoming = all.stream().filter(b -> "ACCEPTED".equals(b.getStatus()) && !b.getEndDate().isBefore(LocalDate.now())).count();
        long completed = all.stream().filter(b -> "COMPLETED".equals(b.getStatus())).count();

        BigDecimal estimatedEarnings = all.stream()
            .filter(b -> "COMPLETED".equals(b.getStatus()))
            .map(Booking::getEstimatedGuideCharge)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal upcomingValue = all.stream()
            .filter(b -> "ACCEPTED".equals(b.getStatus()))
            .map(Booking::getEstimatedGuideCharge)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<QuizAttempt> attempts = quizAttemptRepo.findByGuideIdOrderByAttemptedAtDesc(g.getId());

        return Map.of(
            "profile", guideMapper.toDto(g, true),
            "stats", Map.of(
                "pendingRequests", pending,
                "upcomingTours", upcoming,
                "completedTours", completed,
                "estimatedEarnings", estimatedEarnings,
                "upcomingEstimatedValue", upcomingValue,
                "platformCommission", BigDecimal.ZERO
            ),
            "earningsDisclaimer", "Informational summary only. PlanXTour never collects payments or deducts commission. Tourists settle charges directly with guides.",
            "bookings", all,
            "quizAttempts", attempts
        );
    }

    @PutMapping("/profile")
    @Transactional
    public GuideCardDto updateProfile(@Valid @RequestBody GuideProfileUpdateRequest req) {
        GuideProfile g = requireGuide();
        User u = g.getUser();
        if (req.fullName() != null && !req.fullName().isBlank()) u.setFullName(req.fullName().trim());
        if (req.phone() != null) u.setPhone(req.phone().trim());
        userRepo.save(u);

        if (req.bio() != null) g.setBio(req.bio().trim());
        if (req.experienceYears() != null) g.setExperienceYears(req.experienceYears());
        if (req.serviceCity() != null) g.setServiceCity(req.serviceCity().trim());
        if (req.serviceRadiusKm() != null) g.setServiceRadiusKm(req.serviceRadiusKm());
        if (req.baseLatitude() != null) g.setBaseLatitude(req.baseLatitude());
        if (req.baseLongitude() != null) g.setBaseLongitude(req.baseLongitude());
        if (req.dailyRate() != null) g.setDailyRate(req.dailyRate());
        if (req.halfDayRate() != null) g.setHalfDayRate(req.halfDayRate());
        if (req.hourlyRate() != null) g.setHourlyRate(req.hourlyRate());
        guideRepo.save(g);

        if (req.destinationIds() != null) {
            List<GuideDestination> existing = guideDestRepo.findByGuideId(g.getId());
            guideDestRepo.deleteByGuideId(g.getId());
            guideDestRepo.flush();
            for (Long destId : req.destinationIds().stream().distinct().toList()) {
                boolean wasPassed = existing.stream().anyMatch(e -> e.getDestination().getId().equals(destId) && e.isQuizPassed());
                destRepo.findById(destId).ifPresent(d -> guideDestRepo.save(new GuideDestination(g, d, wasPassed)));
            }
        }
        if (req.languages() != null) {
            guideLangRepo.deleteByGuideId(g.getId());
            guideLangRepo.flush();
            req.languages().stream().map(String::trim).filter(s -> !s.isEmpty()).distinct()
                .forEach(l -> guideLangRepo.save(new GuideLanguage(g, l)));
        }
        if (req.specializations() != null) {
            guideSpecRepo.deleteByGuideId(g.getId());
            guideSpecRepo.flush();
            req.specializations().stream().map(String::trim).filter(s -> !s.isEmpty()).distinct()
                .forEach(s -> guideSpecRepo.save(new GuideSpecialization(g, s)));
        }
        return guideMapper.toDto(g, true);
    }

    @PostMapping("/photo")
    public Map<String, String> uploadPhoto(@RequestParam("file") MultipartFile file) {
        GuideProfile g = requireGuide();
        String url = fileStorageService.storeProfilePhoto(file);
        g.setProfilePhotoPath(url);
        guideRepo.save(g);
        return Map.of("profilePhotoPath", url);
    }

    @PostMapping("/identity")
    public GuideCardDto submitIdentity(
        @RequestParam("idType") String idType,
        @RequestParam("idNumber") String idNumber,
        @RequestParam(value = "document", required = false) MultipartFile document
    ) {
        GuideProfile g = requireGuide();
        g.setIdType(idType.trim());
        g.setIdNumberMasked(FileStorageService.maskIdNumber(idNumber));
        if (document != null && !document.isEmpty()) {
            String stored = fileStorageService.storeIdentityDocument(document);
            g.setIdDocumentPath(stored);
        }
        g.setIdentityVerified(false); // Requires admin review whenever resubmitted
        guideRepo.save(g);
        return guideMapper.toDto(g, true);
    }

    // ===== Quizzes =====
    @GetMapping("/quizzes/destinations")
    public List<Destination> quizDestinations() {
        List<Long> ids = quizQRepo.findDestinationIdsWithQuizzes();
        return destRepo.findAllById(ids);
    }

    @GetMapping("/quizzes/{destinationId}")
    public List<QuizQuestionPublicDto> getQuiz(@PathVariable Long destinationId) {
        return quizService.getQuestionsForGuide(destinationId);
    }

    @PostMapping("/quizzes/submit")
    public QuizAttempt submitQuiz(@Valid @RequestBody QuizSubmitRequest req) {
        return quizService.submitQuiz(requireGuide(), req);
    }

    @GetMapping("/quizzes/attempts")
    public List<QuizAttempt> myAttempts() {
        return quizAttemptRepo.findByGuideIdOrderByAttemptedAtDesc(requireGuide().getId());
    }

    // ===== Availability =====
    @GetMapping("/availability")
    public List<GuideAvailability> listAvailability() {
        return availRepo.findByGuideIdOrderByAvailableDateAsc(requireGuide().getId());
    }

    @PostMapping("/availability")
    public GuideAvailability setAvailability(@Valid @RequestBody GuideAvailabilityRequest req) {
        GuideProfile g = requireGuide();
        GuideAvailability av = availRepo.findByGuideIdAndAvailableDate(g.getId(), req.availableDate())
            .orElseGet(() -> {
                GuideAvailability n = new GuideAvailability();
                n.setGuide(g);
                n.setAvailableDate(req.availableDate());
                return n;
            });
        av.setAvailable(req.available());
        av.setNotes(req.notes());
        return availRepo.save(av);
    }

    @DeleteMapping("/availability/{id}")
    public Map<String, String> deleteAvailability(@PathVariable Long id) {
        GuideProfile g = requireGuide();
        GuideAvailability av = availRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Availability record not found."));
        if (!av.getGuide().getId().equals(g.getId())) throw new AccessDeniedException("Not your availability entry.");
        availRepo.delete(av);
        return Map.of("message", "Availability date removed.");
    }

    // ===== Packages (Informational only) =====
    @GetMapping("/packages")
    public List<GuidePackage> listPackages() {
        return pkgRepo.findByGuideId(requireGuide().getId());
    }

    @PostMapping("/packages")
    public GuidePackage createPackage(@Valid @RequestBody GuidePackageRequest req) {
        GuideProfile g = requireGuide();
        GuidePackage p = new GuidePackage();
        p.setGuide(g);
        if (req.destinationId() != null) p.setDestination(destRepo.findById(req.destinationId()).orElse(null));
        p.setPackageName(req.packageName());
        p.setDurationType(req.durationType());
        p.setDurationHours(req.durationHours());
        p.setIndicativeCharge(req.indicativeCharge());
        p.setDescription(req.description());
        p.setActive(true);
        return pkgRepo.save(p);
    }

    // ===== Bookings =====
    @GetMapping("/bookings")
    public List<Booking> listBookings() {
        return bookingRepo.findByGuideIdOrderByCreatedAtDesc(requireGuide().getId());
    }

    @PostMapping("/bookings/{id}/decision")
    public Booking decideBooking(@PathVariable Long id, @Valid @RequestBody BookingDecisionRequest req) {
        return bookingService.guideDecide(requireGuide(), id, req);
    }

    @PostMapping("/bookings/{id}/confirm-complete")
    public Booking confirmComplete(@PathVariable Long id) {
        return bookingService.confirmComplete(currentUserProvider.requireUser(), id, true);
    }

    private GuideProfile requireGuide() {
        User u = currentUserProvider.requireUser();
        return guideRepo.findByUserId(u.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Guide profile not found."));
    }
}
