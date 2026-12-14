package com.sentinelledger.exception;


public class EventNotFoundException extends RuntimeException {

    private final Long sequenceNumber;

    public EventNotFoundException(Long sequenceNumber) {
        super("Event not found with sequence number: " + sequenceNumber);
        this.sequenceNumber = sequenceNumber;
    }

    public Long getSequenceNumber() {
        return sequenceNumber;
    }
}
