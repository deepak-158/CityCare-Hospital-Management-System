# CityCare Hospital Management System

Spring Boot 3 + MySQL REST API with a React (Vite) front end. Email and password login with JWT.

## Features
- **Patient:** sign up, log in, browse doctors by specialization, book, reschedule and cancel appointments, filter doctors by department, edit profile, add or remove insurance
- **Doctor:** see own appointments, mark them completed
- **Admin:** dashboard stats with blood group chart, add doctors, list patients (paged), view all appointments
- Role-based access (ADMIN, DOCTOR, PATIENT), BCrypt passwords, input validation, double-booking check, clear JSON errors

## Run it
1. Install Java 21, Maven (or use `./mvnw`), MySQL 8 and Node 18+.
2. Start MySQL. The database `hospital_db` is created on first run.
3. Backend:
   ```
   cd backend
   export DB_USERNAME=root DB_PASSWORD=yourpassword   # Windows: set instead of export
   ./mvnw spring-boot:run
   ```
   API runs at http://localhost:8080/api/v1
4. Frontend:
   ```
   cd frontend
   npm install
   npm run dev
   ```
   Open http://localhost:5173

## Default accounts (created on first start)
| Role | Email | Password |
|---|---|---|
| Admin | admin@hospital.com | Admin@123 |
| Doctor | rakesh.mehta@hospital.com | Doctor@123 |

Patients sign up from the UI. Change the admin login with `ADMIN_EMAIL` and `ADMIN_PASSWORD`.

## Configuration (environment variables)
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (32+ chars, set this before deploying), `JWT_EXPIRY_MINUTES`, `CORS_ORIGIN`.

## API
| Method and path | Who | Purpose |
|---|---|---|
| POST /auth/signup, /auth/login | Public | Register a patient, log in |
| GET /public/doctors, /public/departments | Public | List doctors and departments |
| GET, PUT /patients/profile | Patient | View and edit profile |
| GET, POST /patients/appointments | Patient | List and book |
| PUT /patients/appointments/{id}/cancel | Patient | Cancel own appointment |
| PUT /patients/appointments/{id}/reschedule | Patient | Change time and optionally doctor |
| PUT, DELETE /patients/insurance | Patient | Set or remove insurance |
| GET /doctors/appointments | Doctor | Own appointments |
| PUT /doctors/appointments/{id}/complete | Doctor | Mark completed |
| GET /admin/stats, /admin/patients, /admin/appointments | Admin | Reports and lists |
| POST /admin/doctors | Admin | Create a doctor account |
| PUT /admin/appointments/{id}/reassign/{doctorId} | Admin | Move an appointment to another doctor |
| POST /admin/departments | Admin | Create a department |
| POST, DELETE /admin/departments/{id}/doctors/{doctorId} | Admin | Add or remove a doctor |
| PUT /admin/departments/{id}/head/{doctorId} | Admin | Set department head |
| DELETE /admin/departments/{id} | Admin | Delete a department |

Run unit tests with `./mvnw test` (no database needed).
