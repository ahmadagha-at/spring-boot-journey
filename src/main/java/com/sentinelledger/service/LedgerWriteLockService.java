package com.sentinelledger.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class LedgerWriteLockService {
    static final long LEDGER_APPEND_LOCK_KEY = 73_917_291L;

    private final JdbcTemplate jdbcTemplate;

    public LedgerWriteLockService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void acquireAppendLock() {
        jdbcTemplate.execute("SELECT pg_advisory_xact_lock(" + LEDGER_APPEND_LOCK_KEY + ")");
    }
}
