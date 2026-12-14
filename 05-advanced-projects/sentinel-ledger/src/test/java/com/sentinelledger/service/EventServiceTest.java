package com.sentinelledger.service;

import com.sentinelledger.dto.CreateEventRequest;
import com.sentinelledger.dto.EventResponse;
import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.enums.EventType;
import com.sentinelledger.exception.EventNotFoundException;
import com.sentinelledger.repository.SecurityEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class EventServiceTest {
    private SecurityEventRepository repository;
    private LedgerWriteLockService writeLock;
    private EventService service;
    private final Instant now = Instant.parse("2026-08-11T15:30:00Z");

    @BeforeEach
    void setUp() {
        repository = mock(SecurityEventRepository.class);
        writeLock = mock(LedgerWriteLockService.class);
        service = new EventService(repository, new HashService(), Clock.fixed(now, ZoneOffset.UTC), writeLock);
        when(repository.save(any(SecurityEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void firstEventUsesGenesisAndSequenceOne() {
        when(repository.findTopByOrderBySequenceNumberDesc()).thenReturn(Optional.empty());
        EventResponse response = service.createEvent(new CreateEventRequest("server-01", EventType.USER_LOGIN, "Max logged in"));

        verify(writeLock).acquireAppendLock();
        ArgumentCaptor<SecurityEvent> captor = ArgumentCaptor.forClass(SecurityEvent.class);
        verify(repository).save(captor.capture());
        SecurityEvent event = captor.getValue();
        assertThat(event.getSequenceNumber()).isEqualTo(1);
        assertThat(event.getPreviousHash()).isEqualTo("GENESIS");
        assertThat(event.getTimestamp()).isEqualTo(now);
        assertThat(response.hash()).isEqualTo(event.getHash()).hasSize(64);
    }

    @Test
    void secondEventReferencesPreviousHash() {
        SecurityEvent first = validEvent(1, "GENESIS", "first");
        when(repository.findTopByOrderBySequenceNumberDesc()).thenReturn(Optional.of(first));
        EventResponse response = service.createEvent(new CreateEventRequest("server-01", EventType.FILE_ACCESSED, "second"));
        assertThat(response.sequenceNumber()).isEqualTo(2);
        assertThat(response.previousHash()).isEqualTo(first.getHash());
    }

    @Test
    void retrievalMapsEntitiesAndNotFoundIs404DomainException() {
        SecurityEvent first = validEvent(1, "GENESIS", "first");
        when(repository.findAllByOrderBySequenceNumberAsc()).thenReturn(List.of(first));
        when(repository.findBySequenceNumber(1L)).thenReturn(Optional.of(first));
        when(repository.findBySequenceNumber(99L)).thenReturn(Optional.empty());
        assertThat(service.getAllEvents()).hasSize(1);
        assertThat(service.getEventBySequenceNumber(1L).message()).isEqualTo("first");
        assertThatThrownBy(() -> service.getEventBySequenceNumber(99L)).isInstanceOf(EventNotFoundException.class);
    }

    private SecurityEvent validEvent(long sequence, String previousHash, String message) {
        HashService hasher = new HashService();
        String hash = hasher.calculateHash(sequence, now, "server-01", EventType.CUSTOM, message, previousHash);
        return new SecurityEvent(sequence, now, "server-01", EventType.CUSTOM, message, previousHash, hash);
    }
}
