package com.sentinelledger.dto;

import java.time.Instant;


public record LedgerStatsResponse(
        long totalEvents,
        Instant firstEventTimestamp,
        Instant lastEventTimestamp,
        Long latestSequenceNumber,
        String latestHash
) {
}
