package com.sentinelledger.enums;

public enum IntegrityFailureReason {

    /** Sequence numbers have a gap (e.g., 1, 2, 4 — event 3 was deleted) */
    SEQUENCE_GAP,

    /** The first event's previousHash is not "GENESIS" */
    INVALID_GENESIS,

    /** An event's previousHash doesn't match the preceding event's hash */
    PREVIOUS_HASH_MISMATCH,

    /** An event's stored hash doesn't match the recalculated hash (data was modified) */
    HASH_MISMATCH
}
