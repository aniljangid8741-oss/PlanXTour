# PlanXTour — REST API Documentation

All endpoints exchange JSON unless noted otherwise. Session authentication uses an `HttpOnly`, `SameSite=Lax` cookie (`PLANXTOUR_SESSION`).

## 1. Authentication (`/api/auth`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register/tourist` | Public | Register a new tourist account and start session |
| `POST` | `/api/auth/register/guide` | Public | Register a guide (`PENDING` approval until quiz + ID verification) |
| `POST` | `/api/auth/login` | Public | Authenticate via email & password (BCrypt) |
| `POST` | `/api/auth/logout` | Public | Invalidate server session |
| `GET` | `/api/auth/me` | Public | Returns `{ authenticated, user }` |

## 2. Public Portal (`/api/public`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/public/stats` | States, UTs, destinations, attractions, approved guides, quizzes counts |
| `GET` | `/api/public/facets` | Distinct states/UTs, categories, and destination IDs with quizzes |
| `GET` | `/api/public/destinations?q=&state=&category=&regionType=&maxBudget=` | Filtered destination search |
| `GET` | `/api/public/destinations/{id}` | Destination details, attractions, approved guides, and reviews |
| `GET` | `/api/public/attractions?q=&category=&destinationId=` | Search local attractions |
| `GET` | `/api/public/guides?destinationId=&language=&specialization=&maxDailyRate=&minRating=&q=` | Filter approved guides only |
| `GET` | `/api/public/guides/{id}` | Guide profile, packages, reviews, blocked dates & booked ranges |
| `GET` | `/api/public/guides/{id}/availability?startDate=&endDate=` | Check availability & overlap status |
| `GET` | `/api/public/map-data?destinationId=` | Coordinates for destinations, attractions & city-level guide service areas |
| `POST` | `/api/public/budget/calculate` | Calculate stay, food, transport, sightseeing & optional guide totals |

## 3. Tourist Portal (`/api/tourist` — `ROLE_TOURIST`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/tourist/dashboard` | Stats, recent trips, and recent bookings |
| `GET` / `POST` / `DELETE` | `/api/tourist/favourites[/{destinationId}]` | Manage favourite destinations |
| `GET` / `POST` | `/api/tourist/bookings` | View history / send booking request (with double-booking check) |
| `POST` | `/api/tourist/bookings/{id}/cancel` | Cancel own booking |
| `POST` | `/api/tourist/bookings/{id}/confirm-complete` | Tourist confirms tour completion |
| `GET` | `/api/tourist/trips` | List saved trips |
| `POST` | `/api/tourist/trips/generate` | Generate deterministic day-wise itinerary + budget |
| `GET` / `DELETE` | `/api/tourist/trips/{tripId}` | Fetch trip, itinerary items, group expenses & settlements |
| `POST` / `PUT` / `DELETE` | `/api/tourist/trips/{tripId}/items[/{itemId}]` | Manually edit itinerary |
| `GET` | `/api/tourist/trips/{tripId}/pdf` | Download styled itinerary PDF (OpenPDF) |
| `POST` / `DELETE` | `/api/tourist/trips/{tripId}/expenses[/{expenseId}]` | Add/remove shared expense & recalculate splits |
| `GET` / `POST` | `/api/tourist/reviews` | Submit review (allowed **only** after `COMPLETED` booking) |

## 4. Guide Portal (`/api/guide` — `ROLE_GUIDE`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/guide/dashboard` | Profile, verification checklist, zero-commission earnings summary |
| `PUT` | `/api/guide/profile` | Update bio, destinations, languages, specializations, rates |
| `POST` | `/api/guide/photo` | Multipart profile photo upload (`jpg/png/webp`, ≤5 MB) |
| `POST` | `/api/guide/identity` | Submit masked ID details & private document (`jpg/png/pdf`, ≤5 MB) |
| `GET` | `/api/guide/quizzes/destinations` | Destinations with active quizzes |
| `GET` | `/api/guide/quizzes/{destinationId}` | Fetch quiz questions (no correct answers exposed) |
| `POST` | `/api/guide/quizzes/submit` | Auto-grade answers (≥80% passes) |
| `GET` | `/api/guide/quizzes/attempts` | Past quiz attempts |
| `GET` / `POST` / `DELETE` | `/api/guide/availability[/{id}]` | Manage available/blocked dates |
| `GET` / `POST` | `/api/guide/packages` | Manage informational tour packages |
| `GET` | `/api/guide/bookings` | View incoming & historical bookings |
| `POST` | `/api/guide/bookings/{id}/decision` | Accept or reject (`ACCEPTED`/`REJECTED`, re-verifies overlap) |
| `POST` | `/api/guide/bookings/{id}/confirm-complete` | Guide confirms tour completion |

## 5. Admin Portal (`/api/admin` — `ROLE_ADMIN`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/admin/dashboard` | Platform KPI statistics |
| `GET` | `/api/admin/tourists` | List tourists |
| `PATCH` | `/api/admin/users/{id}/toggle-active` | Enable/disable user |
| `GET` | `/api/admin/guides` | List all guides with masked ID metadata |
| `PUT` | `/api/admin/guides/{id}/review` | Verify identity & approve/reject guide |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/admin/destinations[/{id}]` | CRUD destinations |
| `GET` / `POST` / `PUT` / `DELETE` | `/api/admin/attractions[/{id}]` | CRUD attractions |
| `GET` / `POST` / `DELETE` | `/api/admin/quizzes/questions[/{id}]` | CRUD quiz questions |
| `GET` | `/api/admin/quizzes/attempts` | Audit all guide quiz scores |
| `GET` | `/api/admin/bookings` | Monitor all bookings |
| `GET` / `PUT` | `/api/admin/complaints[/{id}]` | View and resolve complaints |
| `GET` / `PATCH` | `/api/admin/reviews[/{id}/toggle-visibility]` | Moderate review visibility |

## 6. Common & Secure File Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/common/complaints` | Authenticated | Submit complaint or feedback |
| `GET` | `/api/common/complaints/mine` | Authenticated | View submitted complaints |
| `GET` | `/api/files/identity/{guideId}` | Owner Guide or Admin | Download private ID proof with `nosniff` |
