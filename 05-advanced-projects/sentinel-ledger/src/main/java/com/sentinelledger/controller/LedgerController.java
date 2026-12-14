package com.sentinelledger.controller;

import com.sentinelledger.dto.LedgerStatsResponse;
import com.sentinelledger.dto.LedgerVerificationResponse;
import com.sentinelledger.service.LedgerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/ledger")
public class LedgerController {
    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/verify")
    public ResponseEntity<LedgerVerificationResponse> verifyLedger() {
        return ResponseEntity.ok(ledgerService.verifyLedger());
    }

    @GetMapping("/stats")
    public ResponseEntity<LedgerStatsResponse> getStats() {
        return ResponseEntity.ok(ledgerService.getStats());
    }
}
