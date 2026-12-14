package com.sentinelledger.service;

import com.sentinelledger.dto.LedgerStatsResponse;
import com.sentinelledger.dto.LedgerVerificationResponse;
import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.enums.IntegrityFailureReason;
import com.sentinelledger.repository.SecurityEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Verifies the complete hash chain and exposes lightweight ledger statistics. */
@Service
public class LedgerService {
    private final SecurityEventRepository repository;
    private final HashService hashService;

    public LedgerService(SecurityEventRepository repository, HashService hashService) {
        this.repository = repository;
        this.hashService = hashService;
    }

    @Transactional(readOnly = true)
    public LedgerVerificationResponse verifyLedger() {
        List<SecurityEvent> events = repository.findAllByOrderBySequenceNumberAsc();
        if (events.isEmpty()) {
            return LedgerVerificationResponse.valid(0);
        }

        SecurityEvent previous = null;
        long expectedSequence = 1L;
        long checked = 0L;

        for (SecurityEvent current : events) {
            long sequence = current.getSequenceNumber();

            if (sequence != expectedSequence) {
                return LedgerVerificationResponse.invalid(
                        checked, sequence, IntegrityFailureReason.SEQUENCE_GAP);
            }

            if (expectedSequence == 1L) {
                if (!EventService.GENESIS_HASH.equals(current.getPreviousHash())) {
                    return LedgerVerificationResponse.invalid(
                            checked, sequence, IntegrityFailureReason.INVALID_GENESIS);
                }
            } else if (!previous.getHash().equals(current.getPreviousHash())) {
                return LedgerVerificationResponse.invalid(
                        checked, sequence, IntegrityFailureReason.PREVIOUS_HASH_MISMATCH);
            }

            String recalculated = hashService.calculateHash(current);
            if (!recalculated.equals(current.getHash())) {
                return LedgerVerificationResponse.invalid(
                        checked, sequence, IntegrityFailureReason.HASH_MISMATCH);
            }

            checked++;
            expectedSequence++;
            previous = current;
        }

        return LedgerVerificationResponse.valid(checked);
    }

    @Transactional(readOnly = true)
    public LedgerStatsResponse getStats() {
        List<SecurityEvent> events = repository.findAllByOrderBySequenceNumberAsc();
        if (events.isEmpty()) {
            return new LedgerStatsResponse(0, null, null, null, null);
        }

        SecurityEvent first = events.getFirst();
        SecurityEvent last = events.getLast();
        return new LedgerStatsResponse(
                events.size(),
                first.getTimestamp(),
                last.getTimestamp(),
                last.getSequenceNumber(),
                last.getHash());
    }
}
