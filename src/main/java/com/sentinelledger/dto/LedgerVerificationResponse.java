package com.sentinelledger.dto;

import com.sentinelledger.enums.IntegrityFailureReason;

public record LedgerVerificationResponse(
        boolean valid,
        long eventsChecked,
        Long firstInvalidSequence,
        IntegrityFailureReason reason
) {

    /** Creates a response for a valid ledger. */
    public static LedgerVerificationResponse valid(long eventsChecked) {
        return new LedgerVerificationResponse(true, eventsChecked, null, null);
    }

    /** Creates a response for an invalid ledger with details about the first failure. */
    public static LedgerVerificationResponse invalid(
            long eventsChecked,
            long firstInvalidSequence,
            IntegrityFailureReason reason) {
        return new LedgerVerificationResponse(false, eventsChecked, firstInvalidSequence, reason);
    }
}
