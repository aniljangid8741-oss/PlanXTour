-- =====================================================================
-- PlanXTour - Smart Travel Planning and Local Guide Booking System
-- MySQL 8 Schema (MySQL Workbench Ready - InnoDB / utf8mb4 / 3NF)
-- Zero-Payment / Zero-Commission Model
-- =====================================================================

CREATE DATABASE IF NOT EXISTS planxtour
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE planxtour;

-- 1. ROLES
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. USERS
CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role_id BIGINT NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role_id),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. TOURIST PROFILES
CREATE TABLE IF NOT EXISTS tourist_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    preferred_city VARCHAR(100),
    travel_style VARCHAR(50),
    preferred_language VARCHAR(60),
    emergency_contact VARCHAR(100),
    bio TEXT,
    CONSTRAINT fk_tourist_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. DESTINATIONS (All 28 States & 8 UTs)
CREATE TABLE IF NOT EXISTS destinations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    state_or_ut VARCHAR(100) NOT NULL,
    region_type VARCHAR(10) NOT NULL,
    city VARCHAR(100) NOT NULL,
    category VARCHAR(40) NOT NULL,
    description TEXT NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    best_season VARCHAR(120) NOT NULL,
    estimated_daily_budget DECIMAL(10, 2) NOT NULL,
    accommodation_per_day DECIMAL(10, 2) NOT NULL DEFAULT 1500.00,
    food_per_day DECIMAL(10, 2) NOT NULL DEFAULT 700.00,
    transport_per_day DECIMAL(10, 2) NOT NULL DEFAULT 500.00,
    sightseeing_per_day DECIMAL(10, 2) NOT NULL DEFAULT 300.00,
    image_url VARCHAR(255),
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dest_name_state (name, state_or_ut),
    INDEX idx_destinations_state (state_or_ut),
    INDEX idx_destinations_category (category),
    CONSTRAINT chk_dest_region_type CHECK (region_type IN ('STATE', 'UT')),
    CONSTRAINT chk_dest_budget_nonneg CHECK (estimated_daily_budget >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. ATTRACTIONS
CREATE TABLE IF NOT EXISTS attractions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    destination_id BIGINT NOT NULL,
    name VARCHAR(140) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    entry_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    visit_duration_hours DECIMAL(4, 1) NOT NULL DEFAULT 2.0,
    recommended_slot VARCHAR(20) NOT NULL DEFAULT 'MORNING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_attractions_destination (destination_id),
    CONSTRAINT fk_attractions_destination FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. GUIDE PROFILES
CREATE TABLE IF NOT EXISTS guide_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    bio TEXT,
    experience_years INT NOT NULL DEFAULT 1,
    service_city VARCHAR(100),
    service_radius_km DOUBLE NOT NULL DEFAULT 25.0,
    base_latitude DOUBLE,
    base_longitude DOUBLE,
    daily_rate DECIMAL(10, 2) NOT NULL DEFAULT 2000.00,
    half_day_rate DECIMAL(10, 2) NOT NULL DEFAULT 1200.00,
    hourly_rate DECIMAL(10, 2) NOT NULL DEFAULT 350.00,
    profile_photo_path VARCHAR(255),
    id_type VARCHAR(50),
    id_number_masked VARCHAR(60),
    id_document_path VARCHAR(255),
    identity_verified TINYINT(1) NOT NULL DEFAULT 0,
    quiz_passed TINYINT(1) NOT NULL DEFAULT 0,
    approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    admin_remarks TEXT,
    average_rating DECIMAL(3, 2) NOT NULL DEFAULT 0.00,
    total_reviews INT NOT NULL DEFAULT 0,
    completed_tours INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_guide_approval (approval_status),
    INDEX idx_guide_rating (average_rating),
    CONSTRAINT fk_guide_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_guide_approval CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. GUIDE DESTINATIONS (Many-to-Many join with verification flag)
CREATE TABLE IF NOT EXISTS guide_destinations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    quiz_passed TINYINT(1) NOT NULL DEFAULT 0,
    UNIQUE KEY uk_guide_dest (guide_id, destination_id),
    INDEX idx_guide_dest_guide (guide_id),
    INDEX idx_guide_dest_dest (destination_id),
    CONSTRAINT fk_guide_dest_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_guide_dest_dest FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. GUIDE LANGUAGES
CREATE TABLE IF NOT EXISTS guide_languages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    language_name VARCHAR(50) NOT NULL,
    UNIQUE KEY uk_guide_lang (guide_id, language_name),
    CONSTRAINT fk_guide_lang_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. GUIDE SPECIALIZATIONS
CREATE TABLE IF NOT EXISTS guide_specializations (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    specialization_name VARCHAR(60) NOT NULL,
    UNIQUE KEY uk_guide_spec (guide_id, specialization_name),
    CONSTRAINT fk_guide_spec_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. QUIZ QUESTIONS (Destination-specific, 10-15 questions per quiz)
CREATE TABLE IF NOT EXISTS quiz_questions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    destination_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    option_a VARCHAR(255) NOT NULL,
    option_b VARCHAR(255) NOT NULL,
    option_c VARCHAR(255) NOT NULL,
    option_d VARCHAR(255) NOT NULL,
    correct_option CHAR(1) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_quiz_q_dest (destination_id),
    CONSTRAINT fk_quiz_q_dest FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE,
    CONSTRAINT chk_quiz_correct_opt CHECK (correct_option IN ('A', 'B', 'C', 'D'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. QUIZ ATTEMPTS
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    total_questions INT NOT NULL,
    correct_answers INT NOT NULL,
    score_percentage DECIMAL(5, 2) NOT NULL,
    passed TINYINT(1) NOT NULL,
    attempted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_quiz_attempts_guide (guide_id),
    CONSTRAINT fk_quiz_attempts_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_quiz_attempts_dest FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. GUIDE AVAILABILITY
CREATE TABLE IF NOT EXISTS guide_availability (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    available_date DATE NOT NULL,
    is_available TINYINT(1) NOT NULL DEFAULT 1,
    notes VARCHAR(200),
    UNIQUE KEY uk_guide_avail (guide_id, available_date),
    INDEX idx_guide_avail_date (guide_id, available_date),
    CONSTRAINT fk_guide_avail_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. GUIDE PACKAGES (Informational only - zero payment processing)
CREATE TABLE IF NOT EXISTS guide_packages (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    guide_id BIGINT NOT NULL,
    destination_id BIGINT NULL,
    package_name VARCHAR(120) NOT NULL,
    duration_type VARCHAR(20) NOT NULL,
    duration_hours INT NOT NULL DEFAULT 8,
    indicative_charge DECIMAL(10, 2) NOT NULL,
    description TEXT,
    active TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_guide_pkg_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_guide_pkg_dest FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE SET NULL,
    CONSTRAINT chk_pkg_duration_type CHECK (duration_type IN ('HOURLY', 'HALF_DAY', 'FULL_DAY', 'MULTI_DAY')),
    CONSTRAINT chk_pkg_charge_nonneg CHECK (indicative_charge >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. BOOKINGS (Coordination only, no payment/commission)
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    booking_reference VARCHAR(30) NOT NULL UNIQUE,
    tourist_id BIGINT NOT NULL,
    guide_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    package_id BIGINT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    rate_type VARCHAR(20) NOT NULL,
    hours_requested INT NULL,
    group_size INT NOT NULL DEFAULT 1,
    estimated_guide_charge DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    special_notes TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    tourist_confirmed_complete TINYINT(1) NOT NULL DEFAULT 0,
    guide_confirmed_complete TINYINT(1) NOT NULL DEFAULT 0,
    guide_response_note TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_bookings_tourist (tourist_id),
    INDEX idx_bookings_guide_dates (guide_id, start_date, end_date, status),
    CONSTRAINT fk_bookings_tourist FOREIGN KEY (tourist_id) REFERENCES users(id),
    CONSTRAINT fk_bookings_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id),
    CONSTRAINT fk_bookings_dest FOREIGN KEY (destination_id) REFERENCES destinations(id),
    CONSTRAINT fk_bookings_pkg FOREIGN KEY (package_id) REFERENCES guide_packages(id) ON DELETE SET NULL,
    CONSTRAINT chk_booking_rate_type CHECK (rate_type IN ('HOURLY', 'HALF_DAY', 'FULL_DAY')),
    CONSTRAINT chk_booking_group_size CHECK (group_size >= 1),
    CONSTRAINT chk_booking_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED', 'COMPLETED')),
    CONSTRAINT chk_booking_dates CHECK (end_date >= start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. TRIPS
CREATE TABLE IF NOT EXISTS trips (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    title VARCHAR(140) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    num_tourists INT NOT NULL DEFAULT 1,
    accommodation_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    food_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    transport_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    sightseeing_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    guide_total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_estimated_cost DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_trips_tourist (tourist_id),
    CONSTRAINT fk_trips_tourist FOREIGN KEY (tourist_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_trips_dest FOREIGN KEY (destination_id) REFERENCES destinations(id),
    CONSTRAINT chk_trip_tourists CHECK (num_tourists >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. ITINERARIES
CREATE TABLE IF NOT EXISTS itineraries (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    day_number INT NOT NULL,
    day_date DATE NULL,
    day_title VARCHAR(150) NOT NULL,
    attraction_id BIGINT NULL,
    time_slot VARCHAR(40) NOT NULL,
    activity_title VARCHAR(160) NOT NULL,
    activity_notes TEXT,
    estimated_cost DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    sort_order INT NOT NULL DEFAULT 1,
    INDEX idx_itineraries_trip (trip_id, day_number, sort_order),
    CONSTRAINT fk_itineraries_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE,
    CONSTRAINT fk_itineraries_attr FOREIGN KEY (attraction_id) REFERENCES attractions(id) ON DELETE SET NULL,
    CONSTRAINT chk_itin_day CHECK (day_number >= 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. GROUP EXPENSES (Expense Splitting per Trip)
CREATE TABLE IF NOT EXISTS group_expenses (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    trip_id BIGINT NOT NULL,
    paid_by_name VARCHAR(100) NOT NULL,
    category VARCHAR(40) NOT NULL,
    description VARCHAR(200) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    split_between_csv VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_group_exp_trip FOREIGN KEY (trip_id) REFERENCES trips(id) ON DELETE CASCADE,
    CONSTRAINT chk_group_exp_amt CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 18. REVIEWS (Allowed only after COMPLETED booking)
CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL UNIQUE,
    tourist_id BIGINT NOT NULL,
    guide_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment TEXT NOT NULL,
    visible TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_reviews_guide (guide_id),
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_tourist FOREIGN KEY (tourist_id) REFERENCES users(id),
    CONSTRAINT fk_reviews_guide FOREIGN KEY (guide_id) REFERENCES guide_profiles(id),
    CONSTRAINT fk_reviews_dest FOREIGN KEY (destination_id) REFERENCES destinations(id),
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. COMPLAINTS
CREATE TABLE IF NOT EXISTS complaints (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    submitted_by_user_id BIGINT NOT NULL,
    booking_id BIGINT NULL,
    subject VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    admin_resolution TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_complaints_user FOREIGN KEY (submitted_by_user_id) REFERENCES users(id),
    CONSTRAINT fk_complaints_booking FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
    CONSTRAINT chk_complaint_status CHECK (status IN ('OPEN', 'IN_REVIEW', 'RESOLVED', 'DISMISSED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 20. FAVOURITES
CREATE TABLE IF NOT EXISTS favourites (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tourist_id BIGINT NOT NULL,
    destination_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_fav_tourist_dest (tourist_id, destination_id),
    INDEX idx_favourites_tourist (tourist_id),
    CONSTRAINT fk_fav_tourist FOREIGN KEY (tourist_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_fav_dest FOREIGN KEY (destination_id) REFERENCES destinations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
