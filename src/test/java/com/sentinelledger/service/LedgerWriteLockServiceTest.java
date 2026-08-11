package com.sentinelledger.service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class LedgerWriteLockServiceTest {
    @Test
    void obtainsPostgresTransactionAdvisoryLock() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        new LedgerWriteLockService(jdbc).acquireAppendLock();
        verify(jdbc).execute(contains("pg_advisory_xact_lock"));
    }
}
