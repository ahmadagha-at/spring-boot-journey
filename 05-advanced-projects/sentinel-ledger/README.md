# SentinelLedger

**SentinelLedger** is a tamper-evident security event ledger built with **Java, Spring Boot, PostgreSQL and SHA-256**, designed to explore secure logging, cryptographic integrity and decentralized verification concepts.

Security events are stored in an **append-only, cryptographically linked chain**, where every event contains the SHA-256 hash of the previous event. This allows SentinelLedger to detect unauthorized modifications, broken links and missing events in the recorded history.

The current version implements the core integrity layer on a single node, with the architecture designed to evolve toward **independent nodes, signed checkpoints and decentralized ledger verification**.


## How It Works

Security events are sent to the REST API:

```json
{
  "source": "server-01",
  "eventType": "USER_LOGIN",
  "message": "User max logged in"
}
```

The backend adds the timestamp, sequence number and cryptographic information before storing the event:

```text
Event #1
previousHash = GENESIS
hash = A
    │
    ▼
Event #2
previousHash = A
hash = B
    │
    ▼
Event #3
previousHash = B
hash = C
```

The SHA-256 hash of each event is calculated from its:

* sequence number
* timestamp
* source
* event type
* message
* previous hash

Changing any of these values changes the resulting hash and breaks the integrity of the ledger.

## Integrity Verification

The complete ledger can be verified using:

```http
GET /api/v1/ledger/verify
```

SentinelLedger checks:

* sequential event numbers
* the `GENESIS` value of the first event
* links between previous and current hashes
* the recalculated SHA-256 hash of every event

A valid ledger returns:

```json
{
  "valid": true,
  "eventsChecked": 125,
  "firstInvalidSequence": null,
  "reason": null
}
```

If an event was modified:

```json
{
  "valid": false,
  "eventsChecked": 72,
  "firstInvalidSequence": 73,
  "reason": "HASH_MISMATCH"
}
```

## Architecture

```text
Client
  │
  ▼
EventController
  │
  ▼
EventService
  ├────► HashService
  │
  ▼
SecurityEventRepository
  │
  ▼
PostgreSQL
```

Ledger verification follows a separate flow:

```text
LedgerController
      │
      ▼
LedgerService
      │
      ▼
Load Events
      │
      ▼
Recalculate & Verify Hash Chain
```

## Tech Stack

* Java 21
* Spring Boot
* Spring Web
* Spring Data JPA
* PostgreSQL
* Flyway
* SHA-256
* Maven
* JUnit 5
* Mockito
* MockMvc

## API

| Method | Endpoint                          | Description                 |
| ------ | --------------------------------- | --------------------------- |
| `POST` | `/api/v1/events`                  | Append a new security event |
| `GET`  | `/api/v1/events`                  | Get all events              |
| `GET`  | `/api/v1/events/{sequenceNumber}` | Get a specific event        |
| `GET`  | `/api/v1/ledger/verify`           | Verify ledger integrity     |
| `GET`  | `/api/v1/ledger/stats`            | Get ledger statistics       |

Existing events cannot be updated or deleted through the API. The ledger is designed to be append-only.

## Running the Project

Requirements:

* Java 21
* Maven
* PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE sentinelledger;
```

Configure the database connection using environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/sentinelledger
DB_USERNAME=postgres
DB_PASSWORD=your_password
```

Run the application:

```bash
mvn spring-boot:run
```

Flyway automatically creates the required database schema.

## Tests

Run all automated tests with:

```bash
mvn clean test
```

The project contains tests for hashing, event creation, ledger verification, API validation and concurrency-related behavior.

More details are available in `TESTING.md`.

## Security Model

SentinelLedger is **tamper-evident**, not absolutely immutable.

The API does not provide update or delete operations for existing events. If stored event data is modified directly in the database without correctly rebuilding the hash chain, SentinelLedger detects the modification during integrity verification.

An attacker with complete control over the database and application could theoretically rewrite an event and recalculate all following hashes. Protecting against that requires an external trust mechanism such as independent nodes or signed checkpoints.

Those mechanisms are intentionally outside the scope of the current version.

## Future Improvements

* Digital signatures for event producers
* Signed ledger checkpoints
* Independent ledger nodes
* Stronger PostgreSQL integration and concurrency tests
