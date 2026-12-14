package com.sentinelledger.service;

import com.sentinelledger.dto.CreateEventRequest;
import com.sentinelledger.dto.EventResponse;
import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.exception.EventNotFoundException;
import com.sentinelledger.repository.SecurityEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {


    public static final String GENESIS_HASH = "GENESIS";

    private final SecurityEventRepository repository;
    private final HashService hashService;
    private final Clock clock;
    private final LedgerWriteLockService ledgerWriteLockService;

    public EventService(SecurityEventRepository repository,
                        HashService hashService,
                        Clock clock,
                        LedgerWriteLockService ledgerWriteLockService) {
        this.repository = repository;
        this.hashService = hashService;
        this.clock = clock;
        this.ledgerWriteLockService = ledgerWriteLockService;
    }


    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {

        // Step 1: serialize all appends at the PostgreSQL transaction level.
        // This also protects the empty-ledger/genesis case where there is no row to lock.
        ledgerWriteLockService.acquireAppendLock();

        // Step 2: now that this transaction owns the append lock, read the latest event.
        Optional<SecurityEvent> latestEvent = repository.findTopByOrderBySequenceNumberDesc();

        // ── Step 3: Determine the next sequence number ───────────────────
        // First event: sequenceNumber = 1
        // Otherwise: previous.sequenceNumber + 1
        long sequenceNumber = latestEvent
                .map(event -> event.getSequenceNumber() + 1)
                .orElse(1L);

        // ── Step 4: Determine previousHash ───────────────────────────────
        // First event: "GENESIS" (documented constant)
        // Otherwise: the hash of the previous event (creating the chain link)
        String previousHash = latestEvent
                .map(SecurityEvent::getHash)
                .orElse(GENESIS_HASH);

        // ── Step 5: Create server timestamp ──────────────────────────────
        // Uses the injected Clock (not Instant.now()) for testability.
        // In production: Clock.systemUTC() → real time
        // In tests: Clock.fixed(...) → deterministic time
        Instant timestamp = Instant.now(clock);

        // ── Step 6: Calculate the SHA-256 hash ───────────────────────────
        // The hash covers ALL fields: sequenceNumber, timestamp, source,
        // eventType, message, AND previousHash.
        // This means: changing ANY field invalidates the hash.
        String hash = hashService.calculateHash(
                sequenceNumber,
                timestamp,
                request.source(),
                request.eventType(),
                request.message(),
                previousHash);

        // ── Step 7: Create the entity ────────────────────────────────────
        SecurityEvent event = new SecurityEvent(
                sequenceNumber,
                timestamp,
                request.source(),
                request.eventType(),
                request.message(),
                previousHash,
                hash);

        // ── Step 8: Save to database ─────────────────────────────────────
        // JPA's save() INSERTs a new row (since id is null).
        // PostgreSQL generates the id (BIGSERIAL).
        SecurityEvent savedEvent = repository.save(event);

        // ── Step 9: Map entity → DTO ─────────────────────────────────────
        // Never return the JPA entity directly. Return a DTO instead.
        return EventResponse.from(savedEvent);
    }


    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents() {
        return repository.findAllByOrderBySequenceNumberAsc()
                .stream()
                .map(EventResponse::from)
                .toList();
    }


    @Transactional(readOnly = true)
    public EventResponse getEventBySequenceNumber(Long sequenceNumber) {
        SecurityEvent event = repository.findBySequenceNumber(sequenceNumber)
                .orElseThrow(() -> new EventNotFoundException(sequenceNumber));

        return EventResponse.from(event);
    }
}
