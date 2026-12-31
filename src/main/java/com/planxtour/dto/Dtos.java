package com.planxtour.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class Dtos {
    private Dtos() {}

    // ===== Auth =====
    public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {}

    public record TouristRegisterRequest(
        @NotBlank @Size(min = 2, max = 120) String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @Size(max = 20) String phone,
        String preferredCity,
        String travelStyle,
        String preferredLanguage
    ) {}

    public record GuideRegisterRequest(
        @NotBlank @Size(min = 2, max = 120) String fullName,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @Size(max = 20) String phone,
        String bio,
        @Min(0) @Max(60) Integer experienceYears,
        String serviceCity,
        @DecimalMin("0") BigDecimal dailyRate,
        @DecimalMin("0") BigDecimal halfDayRate,
        @DecimalMin("0") BigDecimal hourlyRate,
        List<Long> destinationIds,
        List<String> languages,
        List<String> specializations
    ) {}

    public record UserSummary(
        Long id,
        String fullName,
        String email,
        String phone,
        String role,
        boolean active,
        Long guideProfileId,
        String guideApprovalStatus
    ) {}

    // ===== Guide =====
    public record GuideProfileUpdateRequest(
        String fullName,
        String phone,
        String bio,
        @Min(0) @Max(60) Integer experienceYears,
        String serviceCity,
        @DecimalMin("1") @DecimalMax("200") Double serviceRadiusKm,
        Double baseLatitude,
        Double baseLongitude,
        @DecimalMin("0") BigDecimal dailyRate,
        @DecimalMin("0") BigDecimal halfDayRate,
        @DecimalMin("0") BigDecimal hourlyRate,
        List<Long> destinationIds,
        List<String> languages,
        List<String> specializations
    ) {}

    public record IdentitySubmitRequest(
        @NotBlank String idType,
        @NotBlank @Size(min = 4, max = 40) String idNumber
    ) {}

    public record GuideAvailabilityRequest(
        @NotNull LocalDate availableDate,
        boolean available,
        String notes
    ) {}

    public record GuidePackageRequest(
        Long destinationId,
        @NotBlank String packageName,
        @NotBlank String durationType,
        @Min(1) @Max(240) int durationHours,
        @NotNull @DecimalMin("0") BigDecimal indicativeCharge,
        String description
    ) {}

    public record GuideCardDto(
        Long id,
        Long userId,
        String fullName,
        String bio,
        int experienceYears,
        String serviceCity,
        Double serviceRadiusKm,
        Double baseLatitude,
        Double baseLongitude,
        BigDecimal dailyRate,
        BigDecimal halfDayRate,
        BigDecimal hourlyRate,
        String profilePhotoPath,
        boolean identityVerified,
        boolean quizPassed,
        String approvalStatus,
        BigDecimal averageRating,
        int totalReviews,
        int completedTours,
        List<String> destinations,
        List<Long> destinationIds,
        List<String> languages,
        List<String> specializations,
        String idType,
        String idNumberMasked,
        boolean hasIdentityDocument,
        String adminRemarks
    ) {}

    // ===== Quizzes =====
    public record QuizQuestionRequest(
        @NotNull Long destinationId,
        @NotBlank String questionText,
        @NotBlank String optionA,
        @NotBlank String optionB,
        @NotBlank String optionC,
        @NotBlank String optionD,
        @NotBlank @Pattern(regexp = "[ABCD]") String correctOption
    ) {}

    public record QuizQuestionPublicDto(
        Long id,
        Long destinationId,
        String questionText,
        String optionA,
        String optionB,
        String optionC,
        String optionD
    ) {}

    public record QuizSubmitRequest(
        @NotNull Long destinationId,
        @NotEmpty Map<Long, String> answers
    ) {}

    // ===== Destinations & Attractions =====
    public record DestinationRequest(
        @NotBlank String name,
        @NotBlank String stateOrUt,
        @NotBlank @Pattern(regexp = "STATE|UT") String regionType,
        @NotBlank String city,
        @NotBlank String category,
        @NotBlank String description,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotBlank String bestSeason,
        @NotNull @DecimalMin("0") BigDecimal accommodationPerDay,
        @NotNull @DecimalMin("0") BigDecimal foodPerDay,
        @NotNull @DecimalMin("0") BigDecimal transportPerDay,
        @NotNull @DecimalMin("0") BigDecimal sightseeingPerDay,
        String imageUrl
    ) {}

    public record AttractionRequest(
        @NotNull Long destinationId,
        @NotBlank String name,
        @NotBlank String category,
        @NotBlank String description,
        @NotNull Double latitude,
        @NotNull Double longitude,
        @NotNull @DecimalMin("0") BigDecimal entryFee,
        @NotNull @DecimalMin("0.5") BigDecimal visitDurationHours,
        @NotBlank String recommendedSlot
    ) {}

    // ===== Budget & Itinerary =====
    public record BudgetRequest(
        @NotNull Long destinationId,
        @Min(1) @Max(60) int days,
        @Min(1) @Max(50) int tourists,
        BigDecimal customAccommodationPerDay,
        BigDecimal customFoodPerDay,
        BigDecimal customTransportPerDay,
        BigDecimal customSightseeingPerDay,
        Long guideId,
        String guideRateType,
        Integer guideDaysOrHours
    ) {}

    public record BudgetResponse(
        String destinationName,
        int days,
        int tourists,
        BigDecimal accommodationTotal,
        BigDecimal foodTotal,
        BigDecimal transportTotal,
        BigDecimal sightseeingTotal,
        BigDecimal guideTotal,
        BigDecimal grandTotal,
        BigDecimal perPersonTotal,
        String disclaimer
    ) {}

    public record TripGenerateRequest(
        @NotNull Long destinationId,
        @NotBlank String title,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Min(1) @Max(50) int numTourists,
        List<Long> attractionIds,
        Long guideId,
        String guideRateType,
        String notes
    ) {}

    public record ItineraryItemRequest(
        @Min(1) int dayNumber,
        LocalDate dayDate,
        @NotBlank String dayTitle,
        Long attractionId,
        @NotBlank String timeSlot,
        @NotBlank String activityTitle,
        String activityNotes,
        @DecimalMin("0") BigDecimal estimatedCost,
        int sortOrder
    ) {}

    public record GroupExpenseRequest(
        @NotBlank String paidByName,
        @NotBlank String category,
        @NotBlank String description,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String splitBetweenCsv
    ) {}

    // ===== Bookings =====
    public record BookingCreateRequest(
        @NotNull Long guideId,
        @NotNull Long destinationId,
        Long packageId,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotBlank @Pattern(regexp = "HOURLY|HALF_DAY|FULL_DAY") String rateType,
        Integer hoursRequested,
        @Min(1) @Max(50) int groupSize,
        String specialNotes
    ) {}

    public record BookingDecisionRequest(
        @NotBlank @Pattern(regexp = "ACCEPTED|REJECTED") String status,
        String guideResponseNote
    ) {}

    // ===== Reviews & Complaints =====
    public record ReviewRequest(
        @NotNull Long bookingId,
        @Min(1) @Max(5) int rating,
        @NotBlank @Size(min = 5, max = 1500) String comment
    ) {}

    public record ComplaintRequest(
        Long bookingId,
        @NotBlank @Size(max = 160) String subject,
        @NotBlank @Size(min = 10, max = 2000) String description
    ) {}

    public record AdminGuideDecisionRequest(
        Boolean identityVerified,
        @Pattern(regexp = "PENDING|APPROVED|REJECTED") String approvalStatus,
        String adminRemarks
    ) {}

    public record ComplaintResolveRequest(
        @NotBlank @Pattern(regexp = "OPEN|IN_REVIEW|RESOLVED|DISMISSED") String status,
        String adminResolution
    ) {}
}
