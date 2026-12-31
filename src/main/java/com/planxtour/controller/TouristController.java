package com.planxtour.controller;

import com.planxtour.dto.Dtos.*;
import com.planxtour.entity.*;
import com.planxtour.exception.BadRequestException;
import com.planxtour.exception.ConflictException;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import com.planxtour.security.CurrentUserProvider;
import com.planxtour.service.BookingService;
import com.planxtour.service.BudgetAndItineraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RestController
@RequestMapping("/api/tourist")
public class TouristController {

    private final CurrentUserProvider currentUserProvider;
    private final TouristProfileRepository touristProfileRepo;
    private final BookingRepository bookingRepo;
    private final BookingService bookingService;
    private final FavouriteRepository favRepo;
    private final DestinationRepository destRepo;
    private final TripRepository tripRepo;
    private final ItineraryRepository itineraryRepo;
    private final AttractionRepository attrRepo;
    private final GroupExpenseRepository groupExpenseRepo;
    private final ReviewRepository reviewRepo;
    private final GuideProfileRepository guideRepo;
    private final BudgetAndItineraryService itineraryService;

    public TouristController(
        CurrentUserProvider currentUserProvider, TouristProfileRepository touristProfileRepo,
        BookingRepository bookingRepo, BookingService bookingService,
        FavouriteRepository favRepo, DestinationRepository destRepo,
        TripRepository tripRepo, ItineraryRepository itineraryRepo,
        AttractionRepository attrRepo, GroupExpenseRepository groupExpenseRepo,
        ReviewRepository reviewRepo, GuideProfileRepository guideRepo,
        BudgetAndItineraryService itineraryService
    ) {
        this.currentUserProvider = currentUserProvider; this.touristProfileRepo = touristProfileRepo;
        this.bookingRepo = bookingRepo; this.bookingService = bookingService;
        this.favRepo = favRepo; this.destRepo = destRepo;
        this.tripRepo = tripRepo; this.itineraryRepo = itineraryRepo;
        this.attrRepo = attrRepo; this.groupExpenseRepo = groupExpenseRepo;
        this.reviewRepo = reviewRepo; this.guideRepo = guideRepo;
        this.itineraryService = itineraryService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        User u = currentUserProvider.requireUser();
        List<Booking> bookings = bookingRepo.findByTouristIdOrderByCreatedAtDesc(u.getId());
        List<Trip> trips = tripRepo.findByTouristIdOrderByCreatedAtDesc(u.getId());
        List<Favourite> favs = favRepo.findByTouristIdOrderByCreatedAtDesc(u.getId());
        List<Review> reviews = reviewRepo.findByTouristIdOrderByCreatedAtDesc(u.getId());
        TouristProfile profile = touristProfileRepo.findByUserId(u.getId()).orElse(null);

        long activeBookings = bookings.stream().filter(b -> "PENDING".equals(b.getStatus()) || "ACCEPTED".equals(b.getStatus())).count();
        long completedBookings = bookings.stream().filter(b -> "COMPLETED".equals(b.getStatus())).count();

        return Map.of(
            "user", u,
            "profile", profile != null ? profile : Map.of(),
            "stats", Map.of(
                "totalTrips", trips.size(),
                "activeBookings", activeBookings,
                "completedBookings", completedBookings,
                "favourites", favs.size(),
                "reviewsWritten", reviews.size()
            ),
            "recentBookings", bookings.stream().limit(5).toList(),
            "recentTrips", trips.stream().limit(5).toList()
        );
    }

    // ===== Favourites =====
    @GetMapping("/favourites")
    public List<Favourite> listFavourites() {
        return favRepo.findByTouristIdOrderByCreatedAtDesc(currentUserProvider.requireUser().getId());
    }

    @PostMapping("/favourites/{destinationId}")
    public ResponseEntity<Favourite> addFavourite(@PathVariable Long destinationId) {
        User u = currentUserProvider.requireUser();
        Destination d = destRepo.findById(destinationId).orElseThrow(() -> new ResourceNotFoundException("Destination not found."));
        Favourite existing = favRepo.findByTouristIdAndDestinationId(u.getId(), destinationId).orElse(null);
        if (existing != null) return ResponseEntity.ok(existing);
        return ResponseEntity.status(HttpStatus.CREATED).body(favRepo.save(new Favourite(u, d)));
    }

    @DeleteMapping("/favourites/{destinationId}")
    @Transactional
    public Map<String, String> removeFavourite(@PathVariable Long destinationId) {
        favRepo.deleteByTouristIdAndDestinationId(currentUserProvider.requireUser().getId(), destinationId);
        return Map.of("message", "Removed from favourites.");
    }

    // ===== Bookings =====
    @GetMapping("/bookings")
    public List<Booking> listBookings() {
        return bookingRepo.findByTouristIdOrderByCreatedAtDesc(currentUserProvider.requireUser().getId());
    }

    @PostMapping("/bookings")
    public ResponseEntity<Booking> createBooking(@Valid @RequestBody BookingCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(bookingService.createBooking(currentUserProvider.requireUser(), req));
    }

    @PostMapping("/bookings/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id) {
        return bookingService.touristCancel(currentUserProvider.requireUser(), id);
    }

    @PostMapping("/bookings/{id}/confirm-complete")
    public Booking confirmComplete(@PathVariable Long id) {
        return bookingService.confirmComplete(currentUserProvider.requireUser(), id, false);
    }

    // ===== Trips & Itineraries =====
    @GetMapping("/trips")
    public List<Trip> listTrips() {
        return tripRepo.findByTouristIdOrderByCreatedAtDesc(currentUserProvider.requireUser().getId());
    }

    @PostMapping("/trips/generate")
    public ResponseEntity<Map<String, Object>> generateTrip(@Valid @RequestBody TripGenerateRequest req) {
        Trip trip = itineraryService.generateTripAndItinerary(currentUserProvider.requireUser(), req);
        List<Itinerary> items = itineraryRepo.findByTripIdOrderByDayNumberAscSortOrderAsc(trip.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("trip", trip, "items", items));
    }

    @GetMapping("/trips/{tripId}")
    public Map<String, Object> getTrip(@PathVariable Long tripId) {
        Trip trip = requireOwnedTrip(tripId);
        List<Itinerary> items = itineraryRepo.findByTripIdOrderByDayNumberAscSortOrderAsc(tripId);
        List<GroupExpense> expenses = groupExpenseRepo.findByTripIdOrderByCreatedAtDesc(tripId);
        Map<String, Object> splitSummary = itineraryService.calculateExpenseSplit(expenses);
        return Map.of("trip", trip, "items", items, "expenses", expenses, "splitSummary", splitSummary);
    }

    @DeleteMapping("/trips/{tripId}")
    public Map<String, String> deleteTrip(@PathVariable Long tripId) {
        Trip trip = requireOwnedTrip(tripId);
        tripRepo.delete(trip);
        return Map.of("message", "Trip deleted.");
    }

    @PostMapping("/trips/{tripId}/items")
    public Itinerary addItineraryItem(@PathVariable Long tripId, @Valid @RequestBody ItineraryItemRequest req) {
        Trip trip = requireOwnedTrip(tripId);
        Itinerary item = new Itinerary();
        applyItemRequest(item, trip, req);
        return itineraryRepo.save(item);
    }

    @PutMapping("/trips/{tripId}/items/{itemId}")
    public Itinerary updateItineraryItem(@PathVariable Long tripId, @PathVariable Long itemId, @Valid @RequestBody ItineraryItemRequest req) {
        Trip trip = requireOwnedTrip(tripId);
        Itinerary item = itineraryRepo.findById(itemId).orElseThrow(() -> new ResourceNotFoundException("Itinerary item not found."));
        if (!item.getTrip().getId().equals(trip.getId())) throw new AccessDeniedException("Item does not belong to this trip.");
        applyItemRequest(item, trip, req);
        return itineraryRepo.save(item);
    }

    @DeleteMapping("/trips/{tripId}/items/{itemId}")
    public Map<String, String> deleteItineraryItem(@PathVariable Long tripId, @PathVariable Long itemId) {
        Trip trip = requireOwnedTrip(tripId);
        Itinerary item = itineraryRepo.findById(itemId).orElseThrow(() -> new ResourceNotFoundException("Itinerary item not found."));
        if (!item.getTrip().getId().equals(trip.getId())) throw new AccessDeniedException("Item does not belong to this trip.");
        itineraryRepo.delete(item);
        return Map.of("message", "Itinerary item deleted.");
    }

    @GetMapping("/trips/{tripId}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long tripId) {
        Trip trip = requireOwnedTrip(tripId);
        List<Itinerary> items = itineraryRepo.findByTripIdOrderByDayNumberAscSortOrderAsc(tripId);
        byte[] pdf = itineraryService.exportItineraryPdf(trip, items);
        String filename = "PlanXTour-Itinerary-" + trip.getId() + ".pdf";
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }

    // ===== Group Expense Splitting =====
    @PostMapping("/trips/{tripId}/expenses")
    public Map<String, Object> addExpense(@PathVariable Long tripId, @Valid @RequestBody GroupExpenseRequest req) {
        Trip trip = requireOwnedTrip(tripId);
        GroupExpense e = new GroupExpense();
        e.setTrip(trip);
        e.setPaidByName(req.paidByName().trim());
        e.setCategory(req.category().trim());
        e.setDescription(req.description().trim());
        e.setAmount(req.amount());
        e.setSplitBetweenCsv(req.splitBetweenCsv().trim());
        groupExpenseRepo.save(e);
        List<GroupExpense> all = groupExpenseRepo.findByTripIdOrderByCreatedAtDesc(tripId);
        return Map.of("expenses", all, "splitSummary", itineraryService.calculateExpenseSplit(all));
    }

    @DeleteMapping("/trips/{tripId}/expenses/{expenseId}")
    public Map<String, Object> deleteExpense(@PathVariable Long tripId, @PathVariable Long expenseId) {
        Trip trip = requireOwnedTrip(tripId);
        GroupExpense e = groupExpenseRepo.findById(expenseId).orElseThrow(() -> new ResourceNotFoundException("Expense not found."));
        if (!e.getTrip().getId().equals(trip.getId())) throw new AccessDeniedException("Expense does not belong to this trip.");
        groupExpenseRepo.delete(e);
        List<GroupExpense> all = groupExpenseRepo.findByTripIdOrderByCreatedAtDesc(tripId);
        return Map.of("expenses", all, "splitSummary", itineraryService.calculateExpenseSplit(all));
    }

    // ===== Reviews (Only after COMPLETED booking) =====
    @GetMapping("/reviews")
    public List<Review> myReviews() {
        return reviewRepo.findByTouristIdOrderByCreatedAtDesc(currentUserProvider.requireUser().getId());
    }

    @PostMapping("/reviews")
    @Transactional
    public ResponseEntity<Review> submitReview(@Valid @RequestBody ReviewRequest req) {
        User u = currentUserProvider.requireUser();
        Booking b = bookingRepo.findById(req.bookingId())
            .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));
        if (!b.getTourist().getId().equals(u.getId())) {
            throw new AccessDeniedException("You can only review your own bookings.");
        }
        if (!"COMPLETED".equals(b.getStatus())) {
            throw new BadRequestException("Reviews are allowed only after both tourist and guide confirm booking completion.");
        }
        if (reviewRepo.existsByBookingId(b.getId())) {
            throw new ConflictException("You have already reviewed this booking.");
        }

        Review r = new Review();
        r.setBooking(b);
        r.setTourist(u);
        r.setGuide(b.getGuide());
        r.setDestination(b.getDestination());
        r.setRating(req.rating());
        r.setComment(req.comment().trim());
        r.setVisible(true);
        r = reviewRepo.save(r);

        // Recalculate guide average rating
        GuideProfile g = b.getGuide();
        List<Review> all = reviewRepo.findByGuideIdAndVisibleTrueOrderByCreatedAtDesc(g.getId());
        double avg = all.stream().mapToInt(Review::getRating).average().orElse(0.0);
        g.setAverageRating(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        g.setTotalReviews(all.size());
        guideRepo.save(g);

        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }

    private Trip requireOwnedTrip(Long tripId) {
        User u = currentUserProvider.requireUser();
        Trip trip = tripRepo.findById(tripId).orElseThrow(() -> new ResourceNotFoundException("Trip not found."));
        if (!trip.getTourist().getId().equals(u.getId())) {
            throw new AccessDeniedException("You can only access your own trips.");
        }
        return trip;
    }

    private void applyItemRequest(Itinerary item, Trip trip, ItineraryItemRequest req) {
        item.setTrip(trip);
        item.setDayNumber(req.dayNumber());
        item.setDayDate(req.dayDate() != null ? req.dayDate() : trip.getStartDate().plusDays(Math.max(0, req.dayNumber() - 1)));
        item.setDayTitle(req.dayTitle());
        if (req.attractionId() != null) {
            item.setAttraction(attrRepo.findById(req.attractionId()).orElse(null));
        }
        item.setTimeSlot(req.timeSlot());
        item.setActivityTitle(req.activityTitle());
        item.setActivityNotes(req.activityNotes());
        item.setEstimatedCost(req.estimatedCost() != null ? req.estimatedCost() : BigDecimal.ZERO);
        item.setSortOrder(req.sortOrder());
    }
}
