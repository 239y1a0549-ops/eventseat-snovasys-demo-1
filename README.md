# EventSeat — Limited-Capacity Event Booking

A Spring Boot + PostgreSQL backend and React + TypeScript frontend for event booking with temporary holds, automatic expiry, idempotent confirmation, and server-side ownership checks.

## Stack
- Java 21, Spring Boot 3.4, Spring Data JPA, Spring Security, JWT
- PostgreSQL
- React, TypeScript, Vite
- Docker Compose for local PostgreSQL

## Important booking design
- **No overselling:** `events.available_seats` is decremented using one conditional SQL `UPDATE ... WHERE available_seats >= :quantity`. The affected-row count must be exactly one. This is an atomic database operation, not an application-only check.
- **Hold expiry:** expired holds are reclaimed transactionally before new holds and availability reads. A scheduled job also sweeps expired holds every 5 seconds. The hold `expires_at` is stored in the database.
- **Idempotency:** `idempotency_key` has a database unique constraint. A repeated confirmation request with the same key returns the already-created booking.
- **Ownership:** confirm/cancel endpoints look up the hold/booking by both its ID and the authenticated user's ID.

## Run locally

### 1. Prerequisites
- Java 21+
- Node.js 20+
- Docker Desktop (or a local PostgreSQL 16 instance)

### 2. Start PostgreSQL
```bash
docker compose up -d
```

### 3. Start backend
```bash
cd backend
./mvnw spring-boot:run
```
On Windows PowerShell:
```powershell
.\mvnw.cmd spring-boot:run
```
Backend: `http://localhost:8080`

### 4. Start frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: `http://localhost:5173`

## First organiser
Register normally, then promote the account in PostgreSQL for the demo:
```sql
UPDATE app_users SET role = 'ORGANIZER' WHERE email = 'your-email@example.com';
```
Log out and back in to refresh the JWT role claim.

## API overview
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/events`
- `GET /api/events/{id}`
- `POST /api/events` (ORGANIZER)
- `POST /api/events/{id}/holds`
- `POST /api/holds/{id}/confirm` with `Idempotency-Key` header
- `DELETE /api/holds/{id}`
- `DELETE /api/bookings/{id}`
- `GET /api/me/bookings`

All protected endpoints require `Authorization: Bearer <token>`.

## Before deployment
Set environment variables:
- `DATABASE_URL` (JDBC URL, e.g. `jdbc:postgresql://HOST:5432/DB`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET` (at least 32 characters)
- `PORT` (optional; default 8080)

For production, configure HTTPS, a managed PostgreSQL database, strong secrets, backups, and CORS to your exact frontend domain. The included configuration is a deployable baseline; complete the live deployment and verify it from a public browser before submitting.

## Verification status
The implementation includes database-guarded inventory and state transitions, but the full concurrent integration test suite still needs to be run against PostgreSQL before submission. Do not claim the hard gates are verified until those tests and live smoke tests pass.

## Notes
- This project is a working baseline, not a claim of having been deployed. Hosting account creation, GitHub publication, secrets, and final live smoke tests require your account authorization.
