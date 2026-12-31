# PlanXTour — Entity Relationship (ER) Diagram

All 20 normalized PostgreSQL tables are defined in [schema.sql](../database/schema.sql) and mapped 1:1 to JPA entities under `src/main/java/com/planxtour/entity/`.

```mermaid
erDiagram
    ROLES ||--o{ USERS : assigns
    USERS ||--o| TOURIST_PROFILES : extends
    USERS ||--o| GUIDE_PROFILES : extends

    DESTINATIONS ||--o{ ATTRACTIONS : contains
    DESTINATIONS ||--o{ QUIZ_QUESTIONS : has
    DESTINATIONS ||--o{ QUIZ_ATTEMPTS : evaluates
    DESTINATIONS ||--o{ GUIDE_DESTINATIONS : serves
    GUIDE_PROFILES ||--o{ GUIDE_DESTINATIONS : covers

    GUIDE_PROFILES ||--o{ GUIDE_LANGUAGES : speaks
    GUIDE_PROFILES ||--o{ GUIDE_SPECIALIZATIONS : specializes_in
    GUIDE_PROFILES ||--o{ GUIDE_AVAILABILITY : blocks_or_opens
    GUIDE_PROFILES ||--o{ GUIDE_PACKAGES : offers
    GUIDE_PROFILES ||--o{ QUIZ_ATTEMPTS : takes

    USERS ||--o{ BOOKINGS : requests_as_tourist
    GUIDE_PROFILES ||--o{ BOOKINGS : receives_as_guide
    DESTINATIONS ||--o{ BOOKINGS : for_destination
    GUIDE_PACKAGES ||--o{ BOOKINGS : optional_package

    BOOKINGS ||--o| REVIEWS : unlocks_after_completion
    USERS ||--o{ REVIEWS : writes
    GUIDE_PROFILES ||--o{ REVIEWS : rated_by
    DESTINATIONS ||--o{ REVIEWS : about

    USERS ||--o{ FAVOURITES : saves
    DESTINATIONS ||--o{ FAVOURITES : bookmarked

    USERS ||--o{ TRIPS : plans
    DESTINATIONS ||--o{ TRIPS : visits
    TRIPS ||--o{ ITINERARIES : scheduled_items
    ATTRACTIONS ||--o{ ITINERARIES : optional_stop
    TRIPS ||--o{ GROUP_EXPENSES : tracks_shared_bills

    USERS ||--o{ COMPLAINTS : submits
    BOOKINGS ||--o{ COMPLAINTS : optional_reference
```

## Key Relational Constraints & Indexes

- **Unique composite constraints**: `(name, state_or_ut)` on `destinations`, `(guide_id, destination_id)` on `guide_destinations`, `(guide_id, available_date)` on `guide_availability`, `(tourist_id, destination_id)` on `favourites`, and unique `booking_id` on `reviews` (prevents duplicate reviews per tour).
- **Check constraints**: `region_type IN ('STATE','UT')`, `approval_status IN ('PENDING','APPROVED','REJECTED')`, `correct_option IN ('A','B','C','D')`, `rating BETWEEN 1 AND 5`, `end_date >= start_date`, and non-negative monetary columns.
- **Performance indexes**: `idx_users_email`, `idx_destinations_state`, `idx_destinations_category`, `idx_attractions_destination`, `idx_guide_approval`, `idx_bookings_guide_dates` (powers fast overlap/double-booking detection), `idx_itineraries_trip`, `idx_reviews_guide`, and `idx_favourites_tourist`.
