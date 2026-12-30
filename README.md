# Life Line – A Health Assistance Web App

A responsive full-stack healthcare web application built with **Java 21**, **Spring Boot**, **Spring Security**, **Spring Data JPA**, **MySQL 8**, **HTML5**, **CSS3**, **JavaScript (fetch API)**, **Bootstrap 5**, and **Chart.js**.

## Modules Implemented
1. **User Registration & Login** (Spring Security session authentication + BCrypt passwords)
2. **User Dashboard** (KPIs, profile completion, Chart.js appointment breakdown, health tip of the day)
3. **AI Health Assistant Chatbot** *(Clearly labelled Educational Offline Rule-Based Fallback — no paid API needed)*
4. **Symptom Checker** (multi-symptom triage, urgency levels, red-flag emergency alert, specialist link, history)
5. **Doctor Consultation & Appointment Booking** (searchable directory, specialization filter, In-Person/Video booking, cancel/delete)
6. **Health Records Management** (full CRUD vault for prescriptions, lab reports, diagnoses, scans)
7. **Medicine Reminders** (full CRUD + active/paused toggle)
8. **Health Tips** (category filters + full article modal)
9. **Emergency Assistance** (Emergency Medical ID card, 24×7 helplines, personal contacts CRUD)
10. **User Profile Management** (personal + health profile, live BMI calculator, password change)
11. **Admin Dashboard** (`ROLE_ADMIN` protected — system stats chart, user status/role management, all appointments manager, doctors & health tips CRUD)

## Demo Accounts (Auto-seeded on startup)
| Role | Email | Password |
|------|-------|----------|
| **Admin** | `admin@lifeline.com` | `Admin@123` |
| **Patient** | `patient@lifeline.com` | `Patient@123` |

## How to Run
1. Ensure **MySQL 8** is running on `localhost:3306`.
2. Update credentials in `src/main/resources/application.properties` if different from:
   - `spring.datasource.username=root`
   - `spring.datasource.password=Root@153`
   *(Database `lifeline_db` is created automatically via `createDatabaseIfNotExist=true`.)*
3. From `C:\Users\SARASWATI\Downloads\JavaFullStackProj\lifeline`, run:
   ```powershell
   mvn spring-boot:run
   ```
4. Open your browser to: **http://localhost:8085**
