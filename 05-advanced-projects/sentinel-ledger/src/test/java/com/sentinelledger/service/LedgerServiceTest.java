package com.sentinelledger.service;

import com.sentinelledger.dto.LedgerStatsResponse;
import com.sentinelledger.dto.LedgerVerificationResponse;
import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.enums.EventType;
import com.sentinelledger.enums.IntegrityFailureReason;
import com.sentinelledger.repository.SecurityEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LedgerServiceTest {
    private SecurityEventRepository repository;
    private HashService hashService;
    private LedgerService service;
    private final Instant t1 = Instant.parse("2026-08-11T10:00:00Z");
    private final Instant t2 = Instant.parse("2026-08-11T10:01:00Z");

    @BeforeEach
    void setUp() {
        repository = mock(SecurityEventRepository.class);
        hashService = new HashService();
        service = new LedgerService(repository, hashService);
    }

    @Test
    void emptyLedgerIsValid() {
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of());
        assertThat(service.verifyLedger()).isEqualTo(LedgerVerificationResponse.valid(0));
    }

    @Test
    void validChainPasses() {
        SecurityEvent one = event(1, t1, "GENESIS", "one");
        SecurityEvent two = event(2, t2, one.getHash(), "two");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one, two));
        assertThat(service.verifyLedger().valid()).isTrue();
        assertThat(service.verifyLedger().eventsChecked()).isEqualTo(2);
    }

    @Test
    void detectsInvalidGenesis() {
        SecurityEvent one = event(1, t1, "WRONG", "one");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one));
        assertFailure(IntegrityFailureReason.INVALID_GENESIS, 1);
    }

    @Test
    void detectsSequenceGap() {
        SecurityEvent one = event(1, t1, "GENESIS", "one");
        SecurityEvent three = event(3, t2, one.getHash(), "three");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one, three));
        assertFailure(IntegrityFailureReason.SEQUENCE_GAP, 3);
    }

    @Test
    void detectsPreviousHashMismatch() {
        SecurityEvent one = event(1, t1, "GENESIS", "one");
        SecurityEvent two = event(2, t2, "not-the-first-hash", "two");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one, two));
        assertFailure(IntegrityFailureReason.PREVIOUS_HASH_MISMATCH, 2);
    }

    @Test
    void detectsChangedStoredData() {
        String hashForOriginal = hashService.calculateHash(1, t1, "server-01", EventType.CUSTOM, "original", "GENESIS");
        SecurityEvent tampered = new SecurityEvent(1L, t1, "server-01", EventType.CUSTOM, "tampered", "GENESIS", hashForOriginal);
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(tampered));
        assertFailure(IntegrityFailureReason.HASH_MISMATCH, 1);
    }

    @Test
    void detectsManipulationOfLastEventEvenWithoutSuccessor() {
        SecurityEvent one = event(1, t1, "GENESIS", "one");
        String originalHash = hashService.calculateHash(2, t2, "server-01", EventType.CUSTOM, "original last", one.getHash());
        SecurityEvent tamperedLast = new SecurityEvent(2L, t2, "server-01", EventType.CUSTOM, "changed last", one.getHash(), originalHash);
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one, tamperedLast));
        assertFailure(IntegrityFailureReason.HASH_MISMATCH, 2);
    }

    @Test
    void returnsStatsForEmptyAndPopulatedLedger() {
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of());
        assertThat(service.getStats().totalEvents()).isZero();

        SecurityEvent one = event(1, t1, "GENESIS", "one");
        SecurityEvent two = event(2, t2, one.getHash(), "two");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(one, two));
        LedgerStatsResponse stats = service.getStats();
        assertThat(stats.totalEvents()).isEqualTo(2);
        assertThat(stats.firstEventTimestamp()).isEqualTo(t1);
        assertThat(stats.lastEventTimestamp()).isEqualTo(t2);
        assertThat(stats.latestSequenceNumber()).isEqualTo(2);
        assertThat(stats.latestHash()).isEqualTo(two.getHash());
    }

    private SecurityEvent event(long seq, Instant time, String previousHash, String message) {
        String hash = hashService.calculateHash(seq, time, "server-01", EventType.CUSTOM, message, previousHash);
        return new SecurityEvent(seq, time, "server-01", EventType.CUSTOM, message, previousHash, hash);
    }

    private void assertFailure(IntegrityFailureReason reason, long sequence) {
        LedgerVerificationResponse result = service.verifyLedger();
        assertThat(result.valid()).isFalse();
        assertThat(result.reason()).isEqualTo(reason);
        assertThat(result.firstInvalidSequence()).isEqualTo(sequence);
    }
}
