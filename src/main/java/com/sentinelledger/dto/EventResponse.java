package com.sentinelledger.dto;

import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.enums.EventType;

import java.time.Instant;


public record EventResponse(
        Long id,
        Long sequenceNumber,
        Instant timestamp,
        String source,
        EventType eventType,
        String message,
        String previousHash,
        String hash
) {

    /**
     * Factory method: creates an EventResponse from a SecurityEvent entity.
     *
     * Called by EventService after saving an event to the database.
     * This is the ONLY place where entity → DTO conversion happens.
     */
    public static EventResponse from(SecurityEvent event) {
        return new EventResponse(
                event.getId(),
                event.getSequenceNumber(),
                event.getTimestamp(),
                event.getSource(),
                event.getEventType(),
                event.getMessage(),
                event.getPreviousHash(),
                event.getHash()
        );
    }
}
