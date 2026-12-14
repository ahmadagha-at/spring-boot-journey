package com.sentinelledger.controller;

import com.sentinelledger.dto.CreateEventRequest;
import com.sentinelledger.dto.EventResponse;
import com.sentinelledger.service.EventService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@org.springframework.validation.annotation.Validated
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody CreateEventRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        List<EventResponse> events = eventService.getAllEvents();
        return ResponseEntity.ok(events);
    }

    @GetMapping("/{sequenceNumber}")
    public ResponseEntity<EventResponse> getEventBySequenceNumber(
            @PathVariable @Positive Long sequenceNumber) {
        EventResponse response = eventService.getEventBySequenceNumber(sequenceNumber);
        return ResponseEntity.ok(response);
    }
}
