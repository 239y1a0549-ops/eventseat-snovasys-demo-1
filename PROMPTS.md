# PROMPTS.md — AI use and verification log

This file is intended to be maintained during development. The entries below document design decisions and checks; add the actual prompts used during your own iteration and preserve evidence of corrections.

## Initial design
**AI-assisted task:** Design a limited-capacity event booking system with temporary holds, expiry, idempotent confirmation, cancellation, and per-user ownership.

**Decision:** Use PostgreSQL as the concurrency authority. Do not rely on a Java `if` check to protect inventory.

## Critical implementation choices
1. **Oversell protection:** Use a conditional database update:
   `UPDATE events SET available_seats = available_seats - :qty WHERE id = :id AND available_seats >= :qty`.
   Check the affected row count. If zero, reject the hold. This makes concurrent requests serialize at the row update and prevents inventory from becoming negative.
2. **Hold expiry:** Store `expires_at` in PostgreSQL. Reclaim expired holds in a transaction using a guarded state transition (`HELD` → `EXPIRED`) before returning seats. A scheduled sweeper provides automatic cleanup; availability and hold creation also trigger cleanup so an expired hold is not dependent only on scheduler timing.
3. **Idempotency:** Store a unique `(user_id, idempotency_key)` key on the booking. A retry finds and returns the existing booking. The unique database constraint is the final duplicate-prevention guard.
4. **Authorization:** Find holds and bookings using both resource ID and authenticated user ID. Do not trust a user ID supplied by the browser.

## Verification still required before submission
- Run backend tests against PostgreSQL, including parallel hold requests.
- Confirm repeated POST confirm requests with the same idempotency key return the same booking ID.
- Confirm a second user cannot confirm or cancel another user's hold/booking.
- Wait for a hold TTL to lapse and verify availability is restored.
- Deploy, test the public URL from a signed-out browser, and record the URL below.

## AI mistakes / corrections log
Record each real issue encountered while using AI. Do not invent mistakes that did not occur.

| Date/time | AI suggestion or defect | How it was checked | Correction made |
|---|---|---|---|
| To be completed during implementation | | | |

## Deployment record
- Public app URL: not deployed yet
- GitHub repository: not published yet
- Final smoke-test date/time: pending
