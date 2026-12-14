# Testing

SentinelLedger uses automated tests to verify the core ledger logic, cryptographic hashing, API behavior and integrity detection.

## Test Stack

* **JUnit 5** – test framework
* **Mockito** – isolated service and repository mocking
* **MockMvc** – REST API and validation testing
* **Spring Boot Test** – Spring test infrastructure
* **AssertJ** – readable assertions

## Running the Tests

Run the complete test suite:

```bash id="kj35dk"
mvn clean test
```

A successful run should finish with:

```text id="esfysv"
BUILD SUCCESS
```

## HashService Tests

`HashServiceTest` verifies the SHA-256 hashing mechanism.

It checks that:

* identical input produces the same hash
* changing the message changes the hash
* changing the previous hash changes the result
* changing the sequence number changes the result
* UTF-8 input is handled deterministically

These tests ensure that event hashes behave predictably and react to changes in ledger data.

## EventService Tests

`EventServiceTest` verifies event creation and hash-chain construction.

It checks that:

* the first event starts with sequence number `1`
* the first event uses `GENESIS` as its previous hash
* subsequent events receive the next sequence number
* each new event references the previous event's hash
* events can be retrieved correctly
* requesting a non-existing event results in the expected error

## LedgerService Tests

`LedgerServiceTest` verifies the integrity-checking logic.

It covers:

* an empty ledger
* a valid hash chain
* invalid `GENESIS`
* missing sequence numbers
* broken `previousHash` links
* modified event data
* SHA-256 hash mismatches
* manipulation of the final event
* ledger statistics

The final-event test is important because there is no following event that references its hash. SentinelLedger therefore recalculates and verifies the hash of every individual event.

## Controller Tests

`EventControllerTest` and `LedgerControllerTest` use MockMvc to verify the HTTP layer.

They cover:

* successful event creation
* correct HTTP status codes
* request validation
* invalid event types
* event retrieval
* missing events
* ledger verification responses
* ledger statistics responses

## Concurrency

`LedgerWriteLockServiceTest` verifies that SentinelLedger requests the PostgreSQL transaction-level advisory lock used during event creation.

The lock prevents concurrent requests from independently creating the same next sequence number.

Conceptually:

```text id="8e5lqd"
Request A ──► lock ──► Event #21 ──► release
Request B ──► wait ──► Event #22 ──► release
```

The database also enforces a unique constraint on `sequence_number` as an additional integrity safeguard.

## Manual Integrity Test

The tamper-evident behavior can also be demonstrated manually.

First create several events through:

```http id="m09ou6"
POST /api/v1/events
```

Verify the ledger:

```http id="6j4hdm"
GET /api/v1/ledger/verify
```

The result should report:

```json id="sfal6h"
{
  "valid": true
}
```

Then modify an event directly in the development database, bypassing the API:

```sql id="ktgb76"
UPDATE security_events
SET message = 'TAMPERED'
WHERE sequence_number = 2;
```

Verify the ledger again.

SentinelLedger should detect the modification and report a result containing:

```json id="v7c9g0"
{
  "valid": false,
  "firstInvalidSequence": 2,
  "reason": "HASH_MISMATCH"
}
```

## Sequence Gap Test

Deleting an event directly from the development database:

```sql id="j74ndn"
DELETE FROM security_events
WHERE sequence_number = 2;
```

creates a sequence such as:

```text id="z9ff5c"
1 → 3 → 4
```

Ledger verification should detect this as:

```text id="xy41zc"
SEQUENCE_GAP
```

## Test Scope

The automated test suite focuses on the application's business logic and web layer using JUnit, Mockito and MockMvc.

The current version does **not** use Testcontainers or automatically start a real PostgreSQL instance during the test suite. PostgreSQL-specific behavior and direct database tampering can be verified using the manual tests described above.
