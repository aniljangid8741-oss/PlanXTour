# PlanXTour — Academic Project Report

## 1. Title & Overview
**PlanXTour – Smart Travel Planning and Local Guide Booking System**  
A free, open-source, offline-capable full-stack web application built for Indian tourism covering all **28 States and 8 Union Territories**.

## 2. Problem Statement
Travelers visiting Indian destinations often rely on fragmented paid booking portals, expensive API-backed planners, or unverified local contacts. College students and budget travelers need a single, transparent, zero-commission platform to explore destinations, estimate costs, construct editable itineraries, split group expenses, and coordinate safely with knowledgeable local guides without forced online payment processing.

## 3. Objectives
- Maintain a clean, locally stored PostgreSQL catalog covering all 28 Indian states and 8 UTs with accurate coordinates and daily budget averages.
- Provide deterministic, AI-free day-wise itinerary generation with manual editing and downloadable PDF export.
- Ensure guide quality via mandatory destination-specific certification quizzes (10–15 questions, ≥80% pass score) and administrator identity verification.
- Guarantee booking integrity via date availability checking, atomic double-booking prevention, dual-party completion confirmation, and post-completion review gating.
- Operate strictly without payment gateways, commissions, subscriptions, or paid third-party APIs.

## 4. System Architecture
PlanXTour follows a clean layered **Spring Boot MVC / REST Architecture**:
- **Presentation Layer**: Responsive HTML5, Vanilla CSS3, Vanilla JS SPA, and locally bundled Leaflet 1.9.4 + OpenStreetMap (with offline grid fallback).
- **Security Layer**: Spring Security 6, BCrypt (cost 10) password hashing, HttpOnly `SameSite=Lax` sessions, role-based access control, and isolated private file storage for identity documents.
- **Controller Layer**: Dedicated REST controllers (`Auth`, `Public`, `Tourist`, `Guide`, `Admin`, `Common`).
- **Service Layer**: Transactional business logic (`BookingService`, `QuizService`, `BudgetAndItineraryService`, `FileStorageService`, `GuideMapperService`).
- **Data Access Layer**: 20 Spring Data JPA repositories backed by Hibernate and PostgreSQL 16 (3NF normalized schema).

## 5. Key Algorithms & Workflows
1. **Double-Booking Prevention**: Before saving or accepting a booking, `BookingRepository.hasOverlappingAcceptedBooking(...)` checks `start_date <= :endDate AND end_date >= :startDate` against `ACCEPTED` bookings, returning HTTP `409 Conflict` on overlap.
2. **Deterministic Itinerary Scheduler**: Sorts selected attractions by `recommendedSlot` (`MORNING` → `AFTERNOON` → `EVENING`), distributes up to 3 attractions per day across requested dates, inserts cuisine breaks and flexible leisure days, computes entry fees per tourist, and exports cleanly via OpenPDF.
3. **Minimal-Transfer Group Expense Splitter**: Computes each participant's net balance (paid minus equal shares) and greedily pairs largest debtor with largest creditor to minimize offline settlement transactions.
4. **Quiz Auto-Scoring**: Serves active destination quiz questions without `correctOption`, grades submitted maps server-side, persists `QuizAttempt`, and sets `quiz_passed = true` when score ≥ 80.0%.

## 6. Security Controls
- Password hashing via BCrypt.
- Strict endpoint authorization separating `/api/admin/**`, `/api/guide/**`, and `/api/tourist/**`.
- Ownership verification on bookings, trips, itinerary items, expenses, availability entries, and reviews.
- Identity documents stored outside `static/` using UUID filenames, validated extensions/size (≤5 MB), masked ID display, and downloadable only by the owning guide or administrator with `Content-Disposition: attachment` and `X-Content-Type-Options: nosniff`.
- Public guide map pins expose only city-level approximate coordinates and service radius (no private live GPS).

## 7. Future Scope
- Expand destination quizzes to all 78+ seeded destinations.
- Optional offline MBTiles caching for local raster map tiles.
- Multi-language UI translation packs (Hindi, Tamil, Bengali, Marathi, Malayalam).
- Group trip sharing invite links (read-only itinerary views).
