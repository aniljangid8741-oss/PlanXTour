package com.planxtour.config;

import com.planxtour.config.DestinationSeedData.AttrSeed;
import com.planxtour.config.DestinationSeedData.DestSeed;
import com.planxtour.config.QuizSeedData.QSeed;
import com.planxtour.dto.Dtos.TripGenerateRequest;
import com.planxtour.entity.*;
import com.planxtour.repository.*;
import com.planxtour.service.BudgetAndItineraryService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    @Value("${planxtour.seed.enabled:true}")
    private boolean seedEnabled;

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final TouristProfileRepository touristProfileRepo;
    private final GuideProfileRepository guideProfileRepo;
    private final DestinationRepository destRepo;
    private final AttractionRepository attrRepo;
    private final GuideDestinationRepository guideDestRepo;
    private final GuideLanguageRepository guideLangRepo;
    private final GuideSpecializationRepository guideSpecRepo;
    private final GuidePackageRepository guidePkgRepo;
    private final GuideAvailabilityRepository availRepo;
    private final QuizQuestionRepository quizQRepo;
    private final QuizAttemptRepository quizAttemptRepo;
    private final BookingRepository bookingRepo;
    private final ReviewRepository reviewRepo;
    private final ComplaintRepository complaintRepo;
    private final FavouriteRepository favRepo;
    private final TripRepository tripRepo;
    private final GroupExpenseRepository groupExpenseRepo;
    private final BudgetAndItineraryService itineraryService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        RoleRepository roleRepo, UserRepository userRepo, TouristProfileRepository touristProfileRepo,
        GuideProfileRepository guideProfileRepo, DestinationRepository destRepo, AttractionRepository attrRepo,
        GuideDestinationRepository guideDestRepo, GuideLanguageRepository guideLangRepo,
        GuideSpecializationRepository guideSpecRepo, GuidePackageRepository guidePkgRepo,
        GuideAvailabilityRepository availRepo, QuizQuestionRepository quizQRepo,
        QuizAttemptRepository quizAttemptRepo, BookingRepository bookingRepo, ReviewRepository reviewRepo,
        ComplaintRepository complaintRepo, FavouriteRepository favRepo, TripRepository tripRepo,
        GroupExpenseRepository groupExpenseRepo, BudgetAndItineraryService itineraryService,
        PasswordEncoder passwordEncoder
    ) {
        this.roleRepo = roleRepo; this.userRepo = userRepo; this.touristProfileRepo = touristProfileRepo;
        this.guideProfileRepo = guideProfileRepo; this.destRepo = destRepo; this.attrRepo = attrRepo;
        this.guideDestRepo = guideDestRepo; this.guideLangRepo = guideLangRepo;
        this.guideSpecRepo = guideSpecRepo; this.guidePkgRepo = guidePkgRepo;
        this.availRepo = availRepo; this.quizQRepo = quizQRepo;
        this.quizAttemptRepo = quizAttemptRepo; this.bookingRepo = bookingRepo; this.reviewRepo = reviewRepo;
        this.complaintRepo = complaintRepo; this.favRepo = favRepo; this.tripRepo = tripRepo;
        this.groupExpenseRepo = groupExpenseRepo; this.itineraryService = itineraryService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedEnabled) return;

        Role adminRole = ensureRole("ROLE_ADMIN");
        Role touristRole = ensureRole("ROLE_TOURIST");
        Role guideRole = ensureRole("ROLE_GUIDE");

        // 1. Seed All 28 Indian States & 8 Union Territories Destinations + Attractions
        Map<String, Destination> destByName = new LinkedHashMap<>();
        for (DestSeed ds : DestinationSeedData.allDestinations()) {
            Destination d = destRepo.findByNameIgnoreCaseAndStateOrUtIgnoreCase(ds.name(), ds.stateOrUt())
                .orElseGet(() -> {
                    Destination nd = new Destination();
                    nd.setName(ds.name());
                    nd.setStateOrUt(ds.stateOrUt());
                    nd.setRegionType(ds.regionType());
                    nd.setCity(ds.city());
                    nd.setCategory(ds.category());
                    nd.setDescription(ds.description());
                    nd.setLatitude(ds.lat());
                    nd.setLongitude(ds.lng());
                    nd.setBestSeason(ds.bestSeason());
                    nd.setAccommodationPerDay(BigDecimal.valueOf(ds.accommodation()));
                    nd.setFoodPerDay(BigDecimal.valueOf(ds.food()));
                    nd.setTransportPerDay(BigDecimal.valueOf(ds.transport()));
                    nd.setSightseeingPerDay(BigDecimal.valueOf(ds.sightseeing()));
                    nd.setEstimatedDailyBudget(BigDecimal.valueOf(ds.totalDaily()));
                    nd.setImageUrl(ds.imageUrl());
                    nd.setActive(true);
                    return destRepo.save(nd);
                });
            destByName.put(d.getName(), d);

            for (AttrSeed as : ds.attractions()) {
                if (!attrRepo.existsByDestinationIdAndNameIgnoreCase(d.getId(), as.name())) {
                    Attraction a = new Attraction();
                    a.setDestination(d);
                    a.setName(as.name());
                    a.setCategory(as.category());
                    a.setDescription(as.description());
                    a.setLatitude(as.lat());
                    a.setLongitude(as.lng());
                    a.setEntryFee(BigDecimal.valueOf(as.entryFee()));
                    a.setVisitDurationHours(BigDecimal.valueOf(as.durationHours()));
                    a.setRecommendedSlot(as.slot());
                    attrRepo.save(a);
                }
            }
        }

        // 2. Seed Quizzes (12 curated questions per destination)
        for (Map.Entry<String, List<QSeed>> entry : QuizSeedData.quizzesByDestinationName().entrySet()) {
            Destination dest = destByName.get(entry.getKey());
            if (dest != null && quizQRepo.countByDestinationIdAndActiveTrue(dest.getId()) == 0) {
                for (QSeed qs : entry.getValue()) {
                    QuizQuestion qq = new QuizQuestion();
                    qq.setDestination(dest);
                    qq.setQuestionText(qs.q());
                    qq.setOptionA(qs.a());
                    qq.setOptionB(qs.b());
                    qq.setOptionC(qs.c());
                    qq.setOptionD(qs.d());
                    qq.setCorrectOption(qs.correct());
                    qq.setActive(true);
                    quizQRepo.save(qq);
                }
            }
        }

        // 3. Seed Demo Users (Admin, Tourists, Guides)
        User admin = ensureUser("PlanXTour Admin", "admin@planxtour.local", "Admin@123", "9800000001", adminRole);

        User tourist1 = ensureUser("Ananya Sharma", "tourist@planxtour.local", "Tourist@123", "9811112222", touristRole);
        if (touristProfileRepo.findByUserId(tourist1.getId()).isEmpty()) {
            TouristProfile tp = new TouristProfile();
            tp.setUser(tourist1);
            tp.setPreferredCity("Jaipur");
            tp.setTravelStyle("Heritage & Culture");
            tp.setPreferredLanguage("English, Hindi");
            touristProfileRepo.save(tp);
        }

        User tourist2 = ensureUser("Rohan Kulkarni", "rohan@planxtour.local", "Tourist@123", "9811113333", touristRole);
        if (touristProfileRepo.findByUserId(tourist2.getId()).isEmpty()) {
            TouristProfile tp = new TouristProfile();
            tp.setUser(tourist2);
            tp.setPreferredCity("Kochi");
            tp.setTravelStyle("Nature & Photography");
            tp.setPreferredLanguage("English, Marathi");
            touristProfileRepo.save(tp);
        }

        // Approved Guides
        GuideProfile g1 = ensureGuide("Arjun Rathore", "guide@planxtour.local", "Guide@123", "9822221111", guideRole,
            "Licensed heritage storyteller specializing in Rajputana forts, stepwells, and evening food walks in Jaipur and Udaipur.",
            7, "Jaipur", 26.9124, 75.7873, 25.0, 2200, 1300, 400, "APPROVED", true, true,
            List.of(destByName.get("Jaipur"), destByName.get("Udaipur")),
            List.of("English", "Hindi", "French"),
            List.of("Heritage Walks", "Photography", "Food Tours"),
            "Aadhaar", "********4821", 4.85, 2, 14);

        GuideProfile g2 = ensureGuide("Meera Nair", "meera.guide@planxtour.local", "Guide@123", "9822223333", guideRole,
            "Eco-certified backwater & tea-country specialist guiding serene small groups across Alleppey and Munnar.",
            5, "Alappuzha", 9.4981, 76.3388, 30.0, 2000, 1150, 350, "APPROVED", true, true,
            List.of(destByName.get("Alleppey (Alappuzha)"), destByName.get("Munnar")),
            List.of("English", "Malayalam", "Hindi"),
            List.of("Eco & Nature", "Birdwatching", "Culinary"),
            "Passport", "****9104", 4.90, 1, 11);

        GuideProfile g3 = ensureGuide("Vikramaditya Mishra", "vikram.guide@planxtour.local", "Guide@123", "9822224444", guideRole,
            "Historian and classical music enthusiast leading dawn boat rituals, temple walks, and Sarnath excursions.",
            9, "Varanasi", 25.3176, 82.9739, 20.0, 1800, 1000, 320, "APPROVED", true, true,
            List.of(destByName.get("Varanasi"), destByName.get("Agra")),
            List.of("English", "Hindi", "Sanskrit"),
            List.of("Spiritual Heritage", "Architecture", "Cultural Walks"),
            "Driving Licence", "******7732", 4.70, 1, 22);

        GuideProfile g4 = ensureGuide("Tenzin Dorje", "tenzin.guide@planxtour.local", "Guide@123", "9822225555", guideRole,
            "High-altitude trekking and Buddhist monastery guide with wilderness first-aid training across Ladakh.",
            6, "Leh", 34.1526, 77.5771, 40.0, 2600, 1500, 450, "APPROVED", true, true,
            List.of(destByName.get("Leh & Pangong"), destByName.get("Nubra Valley")),
            List.of("English", "Hindi", "Ladakhi"),
            List.of("Adventure & Trekking", "Monastery Heritage", "High-Altitude Safety"),
            "Aadhaar", "********3158", 4.95, 1, 16);

        // Pending guide awaiting admin approval
        ensureGuide("Kavya Deshmukh", "pending.guide@planxtour.local", "Guide@123", "9822226666", guideRole,
            "History postgraduate eager to guide travelers through Hampi's Vijayanagara ruins and Badami caves.",
            2, "Hosapete", 15.3350, 76.4600, 20.0, 1600, 950, 300, "PENDING", false, false,
            List.of(destByName.get("Hampi")),
            List.of("English", "Kannada", "Hindi"),
            List.of("Heritage Walks", "Archaeology"),
            "Voter ID", "******6049", 0.0, 0, 0);

        // 4. Sample Bookings, Reviews, Quiz Attempts, Favourites, Trips, Group Expenses, Complaints
        if (bookingRepo.count() == 0 && destByName.get("Jaipur") != null && destByName.get("Alleppey (Alappuzha)") != null) {
            Booking b1 = new Booking();
            b1.setBookingReference("PXT-DEMO1001");
            b1.setTourist(tourist1);
            b1.setGuide(g1);
            b1.setDestination(destByName.get("Jaipur"));
            b1.setStartDate(LocalDate.now().minusDays(20));
            b1.setEndDate(LocalDate.now().minusDays(19));
            b1.setRateType("FULL_DAY");
            b1.setGroupSize(2);
            b1.setEstimatedGuideCharge(BigDecimal.valueOf(4400));
            b1.setSpecialNotes("Interested in Amber Fort early morning & stepwells.");
            b1.setStatus("COMPLETED");
            b1.setTouristConfirmedComplete(true);
            b1.setGuideConfirmedComplete(true);
            b1.setGuideResponseNote("Glad to host your Pink City heritage tour!");
            b1 = bookingRepo.save(b1);

            Review r1 = new Review();
            r1.setBooking(b1);
            r1.setTourist(tourist1);
            r1.setGuide(g1);
            r1.setDestination(destByName.get("Jaipur"));
            r1.setRating(5);
            r1.setComment("Arjun knew every quiet courtyard and best sunrise angle at Amber Fort. Transparent rates with zero hidden fees!");
            reviewRepo.save(r1);

            Booking b2 = new Booking();
            b2.setBookingReference("PXT-DEMO1002");
            b2.setTourist(tourist2);
            b2.setGuide(g1);
            b2.setDestination(destByName.get("Jaipur"));
            b2.setStartDate(LocalDate.now().minusDays(10));
            b2.setEndDate(LocalDate.now().minusDays(10));
            b2.setRateType("HALF_DAY");
            b2.setGroupSize(3);
            b2.setEstimatedGuideCharge(BigDecimal.valueOf(1300));
            b2.setStatus("COMPLETED");
            b2.setTouristConfirmedComplete(true);
            b2.setGuideConfirmedComplete(true);
            b2 = bookingRepo.save(b2);

            Review r2 = new Review();
            r2.setBooking(b2);
            r2.setTourist(tourist2);
            r2.setGuide(g1);
            r2.setDestination(destByName.get("Jaipur"));
            r2.setRating(5);
            r2.setComment("Super punctual and insightful architectural walk around Hawa Mahal and Jantar Mantar.");
            reviewRepo.save(r2);

            Booking b3 = new Booking();
            b3.setBookingReference("PXT-DEMO1003");
            b3.setTourist(tourist1);
            b3.setGuide(g2);
            b3.setDestination(destByName.get("Alleppey (Alappuzha)"));
            b3.setStartDate(LocalDate.now().plusDays(12));
            b3.setEndDate(LocalDate.now().plusDays(13));
            b3.setRateType("FULL_DAY");
            b3.setGroupSize(4);
            b3.setEstimatedGuideCharge(BigDecimal.valueOf(4000));
            b3.setSpecialNotes("Prefer quiet morning canoe route over crowded jetties.");
            b3.setStatus("ACCEPTED");
            b3.setGuideResponseNote("Confirmed! Let's meet at Alappuzha Finishing Point jetty at 8 AM.");
            bookingRepo.save(b3);

            Booking b4 = new Booking();
            b4.setBookingReference("PXT-DEMO1004");
            b4.setTourist(tourist2);
            b4.setGuide(g3);
            b4.setDestination(destByName.get("Varanasi"));
            b4.setStartDate(LocalDate.now().plusDays(18));
            b4.setEndDate(LocalDate.now().plusDays(19));
            b4.setRateType("FULL_DAY");
            b4.setGroupSize(2);
            b4.setEstimatedGuideCharge(BigDecimal.valueOf(3600));
            b4.setSpecialNotes("Would like sunrise boat ride and Sarnath afternoon visit.");
            b4.setStatus("PENDING");
            bookingRepo.save(b4);
        }

        if (favRepo.findByTouristIdOrderByCreatedAtDesc(tourist1.getId()).isEmpty()) {
            for (String n : List.of("Jaipur", "Alleppey (Alappuzha)", "Leh & Pangong")) {
                if (destByName.get(n) != null) favRepo.save(new Favourite(tourist1, destByName.get(n)));
            }
        }

        if (tripRepo.findByTouristIdOrderByCreatedAtDesc(tourist1.getId()).isEmpty() && destByName.get("Jaipur") != null) {
            Trip trip = itineraryService.generateTripAndItinerary(tourist1, new TripGenerateRequest(
                destByName.get("Jaipur").getId(),
                "Jaipur Heritage Weekend",
                LocalDate.now().plusDays(25),
                LocalDate.now().plusDays(27),
                3,
                null,
                g1.getId(),
                "FULL_DAY",
                "Focus on heritage architecture, photography, and vegetarian local cuisine."
            ));
            GroupExpense ge1 = new GroupExpense();
            ge1.setTrip(trip);
            ge1.setPaidByName("Ananya");
            ge1.setCategory("Accommodation");
            ge1.setDescription("Heritage guesthouse deposit");
            ge1.setAmount(BigDecimal.valueOf(3600));
            ge1.setSplitBetweenCsv("Ananya, Priya, Vikram");
            groupExpenseRepo.save(ge1);

            GroupExpense ge2 = new GroupExpense();
            ge2.setTrip(trip);
            ge2.setPaidByName("Priya");
            ge2.setCategory("Transport");
            ge2.setDescription("Shared cab to Amber & Nahargarh");
            ge2.setAmount(BigDecimal.valueOf(1800));
            ge2.setSplitBetweenCsv("Ananya, Priya, Vikram");
            groupExpenseRepo.save(ge2);
        }

        if (complaintRepo.count() == 0) {
            Complaint c = new Complaint();
            c.setSubmittedBy(tourist2);
            c.setSubject("Sample Feedback: Add more North-East quiz topics");
            c.setDescription("Would love to see destination-specific guide certification quizzes added for Shillong and Gangtok.");
            c.setStatus("OPEN");
            complaintRepo.save(c);
        }

        // Seed quiz attempts for approved guides
        if (quizAttemptRepo.count() == 0) {
            recordAttempt(g1, destByName.get("Jaipur"), 12, 11);
            recordAttempt(g2, destByName.get("Alleppey (Alappuzha)"), 12, 12);
            recordAttempt(g3, destByName.get("Varanasi"), 12, 10);
            recordAttempt(g4, destByName.get("Leh & Pangong"), 12, 11);
        }
    }

    private void recordAttempt(GuideProfile g, Destination d, int total, int correct) {
        if (g == null || d == null) return;
        QuizAttempt a = new QuizAttempt();
        a.setGuide(g);
        a.setDestination(d);
        a.setTotalQuestions(total);
        a.setCorrectAnswers(correct);
        BigDecimal pct = BigDecimal.valueOf(correct * 100.0 / total).setScale(2, java.math.RoundingMode.HALF_UP);
        a.setScorePercentage(pct);
        a.setPassed(pct.compareTo(BigDecimal.valueOf(80)) >= 0);
        quizAttemptRepo.save(a);
    }

    private Role ensureRole(String name) {
        return roleRepo.findByName(name).orElseGet(() -> roleRepo.save(new Role(name)));
    }

    private User ensureUser(String name, String email, String rawPass, String phone, Role role) {
        return userRepo.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User();
            u.setFullName(name);
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode(rawPass));
            u.setPhone(phone);
            u.setRole(role);
            u.setActive(true);
            return userRepo.save(u);
        });
    }

    private GuideProfile ensureGuide(
        String name, String email, String rawPass, String phone, Role role,
        String bio, int exp, String city, double lat, double lng, double radius,
        double daily, double half, double hourly, String approval, boolean idVerified, boolean quizPassed,
        List<Destination> dests, List<String> langs, List<String> specs,
        String idType, String idMasked, double avgRating, int totalReviews, int completedTours
    ) {
        User u = ensureUser(name, email, rawPass, phone, role);
        return guideProfileRepo.findByUserId(u.getId()).orElseGet(() -> {
            GuideProfile g = new GuideProfile();
            g.setUser(u);
            g.setBio(bio);
            g.setExperienceYears(exp);
            g.setServiceCity(city);
            g.setBaseLatitude(lat);
            g.setBaseLongitude(lng);
            g.setServiceRadiusKm(radius);
            g.setDailyRate(BigDecimal.valueOf(daily));
            g.setHalfDayRate(BigDecimal.valueOf(half));
            g.setHourlyRate(BigDecimal.valueOf(hourly));
            g.setApprovalStatus(approval);
            g.setIdentityVerified(idVerified);
            g.setQuizPassed(quizPassed);
            g.setIdType(idType);
            g.setIdNumberMasked(idMasked);
            g.setAverageRating(BigDecimal.valueOf(avgRating));
            g.setTotalReviews(totalReviews);
            g.setCompletedTours(completedTours);
            g = guideProfileRepo.save(g);

            for (Destination d : dests) {
                if (d != null) guideDestRepo.save(new GuideDestination(g, d, quizPassed));
            }
            for (String l : langs) guideLangRepo.save(new GuideLanguage(g, l));
            for (String s : specs) guideSpecRepo.save(new GuideSpecialization(g, s));

            // Add default package & availability
            if (!dests.isEmpty() && dests.get(0) != null) {
                GuidePackage pkg = new GuidePackage();
                pkg.setGuide(g);
                pkg.setDestination(dests.get(0));
                pkg.setPackageName(dests.get(0).getName() + " Highlights Full-Day Walk");
                pkg.setDurationType("FULL_DAY");
                pkg.setDurationHours(8);
                pkg.setIndicativeCharge(BigDecimal.valueOf(daily));
                pkg.setDescription("Curated full-day guided walk covering top landmarks, local stories, and food stops. Pay directly offline upon coordination.");
                guidePkgRepo.save(pkg);
            }
            // Mark a sample unavailable date for testing availability calendar
            GuideAvailability unavail = new GuideAvailability();
            unavail.setGuide(g);
            unavail.setAvailableDate(LocalDate.now().plusDays(45));
            unavail.setAvailable(false);
            unavail.setNotes("Personal holiday");
            availRepo.save(unavail);

            return g;
        });
    }
}
