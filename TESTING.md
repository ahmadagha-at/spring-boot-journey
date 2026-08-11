# SentinelLedger test plan

## Automated tests

Run:

```bash
mvn clean test
```

The test suite covers the cryptographic primitive, append orchestration, complete ledger verification, statistics, and HTTP contracts. Read the tests under `src/test/java` as executable examples of expected behavior.

## Manual PostgreSQL smoke test

After automated tests pass, start PostgreSQL and the application, then perform this sequence:

1. `POST /api/v1/events` three times.
2. `GET /api/v1/events` and confirm sequence numbers are 1, 2, 3.
3. Confirm event 1 has `previousHash=GENESIS`.
4. Confirm event 2 `previousHash` equals event 1 `hash`, and event 3 references event 2.
5. `GET /api/v1/ledger/verify` must be valid and check 3 events.
6. Directly change event 2's message in the **development** PostgreSQL database; verification must fail with `HASH_MISMATCH` at sequence 2.
7. Restore data, delete sequence 2; verification must fail with `SEQUENCE_GAP` at the next stored sequence.
8. Restore data, alter only the final event's message; verification must still fail with `HASH_MISMATCH`.
9. Send blank source/message requests; API must return HTTP 400.
10. Send an unknown `eventType`; API must return HTTP 400.
11. Request a missing sequence; API must return HTTP 404.
12. Confirm the API exposes no event update/delete endpoints.

## Concurrent append smoke test

With a clean development database, send many `POST /api/v1/events` requests concurrently. After all successful responses:

- sequence numbers must be unique and contiguous
- every event must reference the preceding event hash
- `/api/v1/ledger/verify` must return valid

`LedgerWriteLockService` uses `pg_advisory_xact_lock`, so the check also covers simultaneous attempts to create the genesis event.
