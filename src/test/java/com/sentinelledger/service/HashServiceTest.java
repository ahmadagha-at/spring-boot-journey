package com.sentinelledger.service;

import com.sentinelledger.enums.EventType;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class HashServiceTest {
    private final HashService hashService = new HashService();
    private final Instant time = Instant.parse("2026-08-11T15:30:00Z");

    @Test
    void sameInputProducesSameHash() {
        String a = hashService.calculateHash(1, time, "server-01", EventType.USER_LOGIN, "hello", "GENESIS");
        String b = hashService.calculateHash(1, time, "server-01", EventType.USER_LOGIN, "hello", "GENESIS");
        assertThat(a).isEqualTo(b).hasSize(64).matches("[0-9a-f]{64}");
    }

    @Test
    void changingAnyProtectedFieldChangesHash() {
        String base = hashService.calculateHash(1, time, "server-01", EventType.USER_LOGIN, "hello", "GENESIS");
        assertThat(hashService.calculateHash(2, time, "server-01", EventType.USER_LOGIN, "hello", "GENESIS")).isNotEqualTo(base);
        assertThat(hashService.calculateHash(1, time.plusSeconds(1), "server-01", EventType.USER_LOGIN, "hello", "GENESIS")).isNotEqualTo(base);
        assertThat(hashService.calculateHash(1, time, "server-02", EventType.USER_LOGIN, "hello", "GENESIS")).isNotEqualTo(base);
        assertThat(hashService.calculateHash(1, time, "server-01", EventType.LOGIN_FAILED, "hello", "GENESIS")).isNotEqualTo(base);
        assertThat(hashService.calculateHash(1, time, "server-01", EventType.USER_LOGIN, "changed", "GENESIS")).isNotEqualTo(base);
        assertThat(hashService.calculateHash(1, time, "server-01", EventType.USER_LOGIN, "hello", "abc")).isNotEqualTo(base);
    }

    @Test
    void utf8InputIsDeterministic() {
        String a = hashService.calculateHash(1, time, "gerät-01", EventType.CUSTOM, "Müller ✓ 日本語", "GENESIS");
        String b = hashService.calculateHash(1, time, "gerät-01", EventType.CUSTOM, "Müller ✓ 日本語", "GENESIS");
        assertThat(a).isEqualTo(b);
    }
}
