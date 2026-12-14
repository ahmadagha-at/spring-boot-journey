package com.sentinelledger.controller;

import com.sentinelledger.dto.LedgerStatsResponse;
import com.sentinelledger.dto.LedgerVerificationResponse;
import com.sentinelledger.service.LedgerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LedgerController.class)
class LedgerControllerTest {
    @Autowired MockMvc mvc;
    @MockBean LedgerService ledgerService;

    @Test
    void verificationEndpointReturnsVerificationResult() throws Exception {
        when(ledgerService.verifyLedger()).thenReturn(LedgerVerificationResponse.valid(3));
        mvc.perform(get("/api/v1/ledger/verify"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.eventsChecked").value(3));
    }

    @Test
    void statsEndpointReturnsStats() throws Exception {
        Instant t = Instant.parse("2026-08-11T15:30:00Z");
        when(ledgerService.getStats()).thenReturn(new LedgerStatsResponse(1, t, t, 1L, "a".repeat(64)));
        mvc.perform(get("/api/v1/ledger/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvents").value(1))
                .andExpect(jsonPath("$.latestSequenceNumber").value(1));
    }
}
