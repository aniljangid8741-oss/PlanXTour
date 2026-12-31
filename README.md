# PlanXTour – Smart Travel Planning and Local Guide Booking System

A complete, college-level, full-stack web application built with **Java 17, Spring Boot 3, Spring Security, Spring Data JPA, MySQL 8 (MySQL Workbench ready), HTML/CSS/JavaScript, Leaflet + OpenStreetMap, and OpenPDF**.

Designed to run **100% locally and free**, with **no payment gateways, no UPI, no commission, no subscriptions, no paid APIs, and no AI dependencies**.

---

## Core Highlights

- **4 Complete Portals**: Public, Tourist, Guide, and Admin
- **All 28 Indian States & 8 Union Territories**: 77 curated destinations and 216 attractions with local coordinates and per-day budget breakdowns
- **Zero-AI Day-Wise Itinerary Generator**: Deterministic slot-balancing scheduler with manual editing and offline **PDF export** (via OpenPDF)
- **Group Expense Splitting**: Tracks shared trip bills and computes minimal settlement transfers
- **Certified Guide Onboarding**: Destination-specific quizzes (12 questions each, auto-scored, ≥80% passing requirement) + Admin identity verification & approval
- **Double-Booking Prevention**: Server-side overlap detection against accepted bookings and guide-blocked dates
- **Verified Post-Completion Reviews**: Reviews unlock strictly after *both* tourist and guide confirm tour completion
- **Offline-Ready Interactive Map**: Bundled local **Leaflet 1.9.4** + OpenStreetMap tiles (optional when offline) with an automatic coordinate-grid canvas fallback. Exposes only city-level guide service areas—never private live GPS.
- **Strong Security**: BCrypt password hashing, role-based access control (`ROLE_TOURIST`, `ROLE_GUIDE`, `ROLE_ADMIN`), HttpOnly SameSite=Lax sessions, ownership checks, and private non-static identity document storage.

---

## Prerequisites

- **Java 17+** (Java 21 compatible; Maven targets release 17)
- **Apache Maven 3.8+**
- **MySQL 8.0+ & MySQL Workbench**

---

## Quick Local Setup (MySQL Workbench)

### 1. Open and Run Schema in MySQL Workbench

1. Open **MySQL Workbench** and connect to your local MySQL server (`localhost:3306`).
2. Go to **File → Open SQL Script…**, select [`database/schema.sql`](database/schema.sql), and click the ⚡ **Execute** button.
3. *(Optional)* Open [`database/seed_data.sql`](database/seed_data.sql) and click ⚡ **Execute** to pre-load all 480 rows immediately (Spring Boot's `DataInitializer` also seeds automatically on first launch if tables are empty).
4. Refresh the **Schemas** sidebar in MySQL Workbench — you will see `planxtour` with all **20 tables**.

### 2. Configure Credentials (if different from `root` / `root`)

Set environment variables or update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/planxtour?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Run Automated Tests

```bash
mvn test
```

### 4. Start the Application

```bash
mvn spring-boot:run
```

Open **http://localhost:8080** in your browser.

---

## Local Demo Credentials

| Portal | Email | Password |
|---|---|---|
| **Tourist** | `tourist@planxtour.local` | `Tourist@123` |
| **Guide (Approved)** | `guide@planxtour.local` | `Guide@123` |
| **Guide (Pending)** | `pending.guide@planxtour.local` | `Guide@123` |
| **Admin** | `admin@planxtour.local` | `Admin@123` |

---

## Environment Variable Overrides

| Variable | Default |
|---|---|
| `PORT` | `8080` |
| `DB_URL` | `jdbc:mysql://localhost:3306/planxtour?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | `root` |
| `UPLOAD_PROFILE_DIR` | `./uploads/profiles` |
| `UPLOAD_IDENTITY_DIR` | `./uploads/identity` |

---

## Project Structure

```
planxtour/
├── pom.xml
├── database/
│   ├── schema.sql                # Normalized PostgreSQL DDL (20 tables)
│   └── seed_data.sql             # Exported SQL seed dataset
├── docs/
│   ├── API_DOCUMENTATION.md      # Complete REST API reference
│   ├── ER_DIAGRAM.md             # Mermaid ER diagram & relationships
│   ├── PROJECT_REPORT.md         # College-ready academic project report
│   └── TESTING_GUIDE.md          # Automated & manual test cases
└── src/
    ├── main/java/com/planxtour/
    │   ├── config/               # Seed data, DataInitializer, FileStorageConfig
    │   ├── controller/           # Auth, Public, Tourist, Guide, Admin, Common
    │   ├── dto/                  # Validated Java 17 record DTOs
    │   ├── entity/               # 20 JPA entities
    │   ├── exception/            # GlobalExceptionHandler & custom exceptions
    │   ├── repository/           # 20 Spring Data JPA repositories
    │   ├── security/             # SecurityConfig, UserDetailsService, CurrentUser
    │   └── service/              # Booking, Quiz, Budget/Itinerary/PDF, FileStorage
    ├── main/resources/
    │   ├── application.properties
    │   └── static/               # HTML/CSS/JS frontend + local images + Leaflet 1.9.4
    └── test/java/com/planxtour/  # Full Spring Boot MockMvc integration tests
```

---

## Important Restrictions Honored

- No UPI / payment gateway integration
- No commission or subscription logic
- No paid APIs or paid map keys
- No AI/LLM calls
- No hotel/flight booking subsystem
- Guide charges are strictly informational for direct offline coordination
