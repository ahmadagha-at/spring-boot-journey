package com.sentinelledger.entity;

import com.sentinelledger.enums.EventType;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "security_events")
public class SecurityEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sequence_number", nullable = false, unique = true)
    private Long sequenceNumber;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    @Column(name = "source", nullable = false, length = 100)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 50)
    private EventType eventType;

    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    @Column(name = "previous_hash", nullable = false, length = 64)
    private String previousHash;

    @Column(name = "hash", nullable = false, length = 64)
    private String hash;

    protected SecurityEvent() {
    }

    public SecurityEvent(Long sequenceNumber, Instant timestamp, String source,
                         EventType eventType, String message, String previousHash, String hash) {
        this.sequenceNumber = sequenceNumber;
        this.timestamp = timestamp;
        this.source = source;
        this.eventType = eventType;
        this.message = message;
        this.previousHash = previousHash;
        this.hash = hash;
    }

    // ── Getters ───────────────────────────────────────────────────────────
    // No setters! Once created, an event is immutable.
    // This enforces the append-only ledger design at the Java level.

    public Long getId() {
        return id;
    }

    public Long getSequenceNumber() {
        return sequenceNumber;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getSource() {
        return source;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    public String getHash() {
        return hash;
    }
}
