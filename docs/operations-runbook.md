# Stalled transaction review

## Purpose
Identify payments that may be waiting on fraud decisions, external dependencies
or processing completion. This is an investigation queue, not reconciliation
with an external bank or a ledger repair tool.

## Query
`GET /api/v1/payments/operations/stalled?olderThanMinutes=15&limit=50`

Requires a signed JWT with the `ROLE_ADMIN` realm role.
- Age: 1–10,080 minutes; default 15.
- Limit: 1–200; default 50.
- Returns only PENDING and PROCESSING rows at or before the UTC cutoff.
- Rows are ordered by oldest update time, then payment ID.
- `truncated: true` means more matching rows exist than returned.

## Triage
1. Record the payment ID, status and timestamp.
2. Inspect Kafka consumer health and the payment outbox for the ID.
3. Check fraud decisions, dependency availability and correlated traces.
4. For a PROCESSING payment, independently confirm both ledger mutations and
   their references before any recovery decision. A timeout is not proof that
   a debit failed.
5. Escalate uncertain outcomes for manual reconciliation. Do not blindly
   re-trigger processing or credit/debit requests.

The endpoint does not change any payment, trigger retries, expose account IDs,
or assert that an old payment is incorrect. The partial index in Flyway V4
supports the query without indexing terminal payment states.
