package com.sentinelledger.util;

import com.sentinelledger.enums.EventType;

import java.nio.charset.StandardCharsets;
import java.time.Instant;


public final class HashPayloadBuilder {

    private HashPayloadBuilder() {}

    public static String buildPayload(
            long sequenceNumber,
            Instant timestamp,
            String source,
            EventType eventType,
            String message,
            String previousHash) {

        StringBuilder sb = new StringBuilder();

        appendField(sb, String.valueOf(sequenceNumber));
        sb.append('|');
        appendField(sb, timestamp.toString());  // ISO-8601: "2026-08-11T15:30:00Z"
        sb.append('|');
        appendField(sb, source);
        sb.append('|');
        appendField(sb, eventType.name());      // Enum name: "USER_LOGIN"
        sb.append('|');
        appendField(sb, message);
        sb.append('|');
        appendField(sb, previousHash);

        return sb.toString();
    }

    private static void appendField(StringBuilder sb, String value) {
        int byteLength = value.getBytes(StandardCharsets.UTF_8).length;
        sb.append(byteLength).append(':').append(value);
    }
}
