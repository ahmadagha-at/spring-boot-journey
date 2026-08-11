package com.sentinelledger.service;

import com.sentinelledger.entity.SecurityEvent;
import com.sentinelledger.enums.EventType;
import com.sentinelledger.util.HashPayloadBuilder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class HashService {

    public String calculateHash(
            long sequenceNumber,
            Instant timestamp,
            String source,
            EventType eventType,
            String message,
            String previousHash) {

        // Step 1: Build canonical payload (deterministic, unambiguous string)
        String canonicalPayload = HashPayloadBuilder.buildPayload(
                sequenceNumber, timestamp, source, eventType, message, previousHash);

        // Step 2: Compute SHA-256
        return sha256(canonicalPayload);
    }

    public String calculateHash(SecurityEvent event) {
        return calculateHash(
                event.getSequenceNumber(),
                event.getTimestamp(),
                event.getSource(),
                event.getEventType(),
                event.getMessage(),
                event.getPreviousHash());
    }


    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
