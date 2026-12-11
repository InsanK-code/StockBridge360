# StockBridge 360

**Smart Scrap Metal & Recycling Inventory Management System**  
CPAN228 Web Application Development · CircularCode Developers

## Overview
StockBridge 360 is a Spring Boot/Thymeleaf inventory management demo for weight-based scrap-metal operations. The main web application handles materials, warehouses, stock lots, purchasing, sales and role-based user access. A separate Spring Boot alert service provides a REST API and independent database.

## Requirements
- Java JDK **17 or newer** (JDK 21 recommended)
- Apache Maven 3.9+
- Docker Desktop for the QA PostgreSQL profile
- Internet connection on first build for Maven dependencies and Bootstrap CDN

## Quick start — Windows PowerShell
Open **two terminals** at the project root:

**Terminal 1: Alert service (dev/H2)**
```powershell
mvn -pl stockbridge-alert-service spring-boot:run -Dspring-boot.run.profiles=dev
```
**Terminal 2: Web application (persistent H2)**
```powershell
mvn -pl stockbridge-web spring-boot:run
```
Open http://localhost:8080.

**Demo admin account:** `admin@stockbridge.local` / `ChangeMe123!`  
This is for **local demonstration only**. Change or remove this account before any deployment. New registered users receive the STAFF role. An ADMIN can promote them to MANAGER in Administration.

> If PowerShell interprets the Maven profile property unexpectedly, use `mvn -pl stockbridge-alert-service spring-boot:run "-Dspring-boot.run.profiles=dev"`.

## QA profile with PostgreSQL
1. Start Docker Desktop.
2. From the root run `docker compose up -d`.
3. Start the alert service with:
   `mvn -pl stockbridge-alert-service spring-boot:run "-Dspring-boot.run.profiles=qa"`
4. Start the web app as above.
5. Stop database: `docker compose down` (data persists in Docker volume).

The QA profile uses a separate PostgreSQL database, while the dev profile uses H2 memory. Change example passwords before publishing or deploying.

## Features
- Public home, About, and How it works pages
- Login/logout, BCrypt registration, STAFF/MANAGER/ADMIN roles
- Material catalog with validated form, JPA pagination, name/category filters, name/price/date sorting
- Persistent sample data seeded on first launch (Java initializer)
- Stock lots by yard, supplier and material
- Purchase posting increases inventory and checks warehouse capacity
- Sale posting consumes oldest stock lots first and blocks overselling
- Admin role management and catalog delete action
- Remote alerts via RestTemplate; dashboard stays available when service is down
- Responsive Bootstrap interface

## Architecture
```text
Browser -> Spring MVC / Thymeleaf (port 8080)
             | Spring Security (BCrypt + database users)
             | Spring Data JPA -> H2 file database
             | RestTemplate + Basic Auth
             v
          Alert REST service (port 8081)
             | independent Spring Security user
             | Spring Data JPA
             +-> dev: H2 in-memory
             +-> qa: PostgreSQL in Docker
```

## REST API
HTTP Basic: username `bridge`, password `bridge-dev-password` (development only).

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/alerts` | List alerts |
| GET | `/api/alerts/{id}` | Get one; 404 if absent |
| GET | `/api/alerts/search?severity=WARNING&status=OPEN` | Filter by two parameters |
| POST | `/api/alerts` | Create; 201 |
| PUT | `/api/alerts/{id}` | Update; 404 if absent |
| DELETE | `/api/alerts/{id}` | Delete; 204 or 404 |

POST/PUT JSON example:
```json
{"message":"West Yard nearing capacity","severity":"WARNING","status":"OPEN"}
```

## Suggested demo walkthrough
1. Open home, About and How it works.
2. Sign in as admin; show dashboard and populated inventory.
3. Filter catalog by category and sort by price.
4. Add a material; show validation on an invalid submission.
5. Post a purchase and show stock weight increase.
6. Attempt an oversized sale (rejected); post a valid sale.
7. Register a staff account; show access restrictions and promote via admin.
8. Show alert service, create an alert from admin, and demonstrate graceful offline status.
9. Run the QA profile against Docker PostgreSQL.

## Team members
- Insan Mohammed Kamilu
- Parmvir Sanghera

**Team:** CircularCode Developers

**Course:** CPAN228 - Web Application Development

Individual contributions will be documented based on completed work.

## Known limitations
Classroom demo only: default demo credentials must not be used in production. The dev alert database is in memory and resets on restart. Supplier/warehouse CRUD, audit logging and concurrency-safe stock allocation remain outside this update. The web app seeds sample data with a Java runner. Instructor feedback has not been supplied for review.

## Deliverable 2 — security continuation

Local demo accounts (all use `ChangeMe123!`): `admin@stockbridge.local`, `manager@stockbridge.local`, `staff@stockbridge.local`. These are classroom-only credentials. New registrations receive STAFF privileges; administrators can change roles. ADMIN can edit/delete materials and manage roles; MANAGER can add materials and record transactions; STAFF can view records and record transactions but cannot add catalog materials or access administration.

Run `mvn -pl stockbridge-web spring-boot:run` from the root. Visit http://localhost:8080. In Administration, choose Edit beside a material, update its price and save. Referenced materials cannot be deleted. Sign out and test each demo account. Run `mvn -pl stockbridge-web test` for automated access-control checks.

Submission video: show public home, registration, invalid login, successful login, staff/manager restrictions, admin edit and delete (use an unreferenced test material), role management and logout. Verify each feature locally before submission.

## Deliverable 3 — final integration
Architecture: browser → Spring Boot web (8080, independent H2 file database) → RestTemplate with HTTP Basic authentication → alert service (8081, independent H2 memory database in dev). The service owns alert records and calculates status totals and critical-open counts via GET /api/alerts/summary. The dedicated /alerts page shows live data and allows administrators to create, update and delete alerts; other authenticated users can view them. Offline requests are handled with bounded timeouts and a warning banner.

From the repository root, use two terminals:
```powershell
mvn -pl stockbridge-alert-service spring-boot:run
```
```powershell
mvn -pl stockbridge-web spring-boot:run
```
Open http://localhost:8080/alerts after login. API demo: `curl.exe -u bridge:bridge-dev-password http://localhost:8081/api/alerts/summary`. Use environment variables ALERTS_USER and ALERTS_PASSWORD on both services to override classroom defaults. Stop the alert service with Ctrl+C and refresh the alerts page to demonstrate graceful degradation. Restart it to restore connectivity.

Validation before submission: run `mvn clean verify`, exercise alert create/update/delete and verify summary counts, check staff cannot write, and verify offline behavior. Final runtime testing completed on December 11, 2026. Maven clean verify passed for all modules. All five automated security tests passed with zero failures and errors. Alert creation, retrieval, updating, deletion, live statistics and offline behavior were manually verified. Update the team contributions section with actual individual work and instructor feedback before submitting.
