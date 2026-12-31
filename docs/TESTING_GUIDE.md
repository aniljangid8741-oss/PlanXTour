# PlanXTour — Testing Guide

## 1. Automated Integration Test Suite

Run the full Spring Boot + MockMvc integration test suite (uses H2 in PostgreSQL compatibility mode so it works identically on machines with or without a live PostgreSQL instance):

```bash
mvn test
```

### Verified Automated Scenarios ([PlanXTourIntegrationTests.java](../src/test/java/com/planxtour/PlanXTourIntegrationTests.java))

1. **All 28 States & 8 UTs Seed Check** — confirms `states == 28`, `unionTerritories == 8`, and `destinations >= 72`.
2. **Registration, Login & RBAC** — tourist signup, role isolation (`403` for unauthorized roles, `401` for anonymous), and Admin dashboard access.
3. **Quiz Scoring & Guide Approval** — verifies answers are never leaked on GET, <80% fails, 10/12 (83.33%) passes, unapproved guides cannot be booked, admin approval works, and cross-guide ID downloads are blocked (`403`).
4. **Availability, Double-Booking Prevention & Dual Completion Reviews** — blocking a date rejects requests (`409`), overlapping accepted bookings return `409`, reviews fail before mutual completion (`400`), mutual confirmation transitions status to `COMPLETED`, and post-completion review succeeds (`201`).
5. **Budget Calculation, Itinerary Generation & PDF Export** — verifies non-zero budget totals, day-wise itinerary creation, and valid PDF magic bytes (`%PDF-`).

## 2. Manual End-to-End Checklist (Local Browser)

1. Open `http://localhost:8080` and verify hero stats (`28` states, `8` UTs, `0%` commission).
2. Filter **Destinations** by State/UT (`Kerala`, `Ladakh`, `Puducherry`), Category, and Max Daily Budget.
3. Open **Map**, pick a destination (e.g., `Jaipur`), and verify attraction pins and dashed guide service area circle. Disconnect internet to confirm the local coordinate grid fallback still works.
4. Use **Budget Calculator** with 4 days, 3 tourists, and an optional guide.
5. Log in as **Tourist** (`tourist@planxtour.local` / `Tourist@123`):
   - Generate a new itinerary, add/delete an activity, download PDF.
   - Add a group expense and confirm settlement suggestions update.
   - Toggle favourite destinations.
6. Log in as **Guide** (`guide@planxtour.local` / `Guide@123`):
   - Check zero-commission earnings summary.
   - Take a destination quiz and verify instant grading.
   - Block a future date and verify availability API blocks it.
7. Log in as **Admin** (`admin@planxtour.local` / `Admin@123`):
   - Inspect `Kavya Deshmukh` (pending guide), verify & approve.
   - Add/delete a destination, attraction, and quiz question.
   - Resolve the sample complaint and toggle review visibility.
