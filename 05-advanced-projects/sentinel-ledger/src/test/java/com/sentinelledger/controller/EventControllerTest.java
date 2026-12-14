package com.sentinelledger.controller;

import com.sentinelledger.dto.EventResponse;
import com.sentinelledger.enums.EventType;
import com.sentinelledger.exception.EventNotFoundException;
import com.sentinelledger.exception.GlobalExceptionHandler;
import com.sentinelledger.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EventController.class)
@Import(GlobalExceptionHandler.class)
class EventControllerTest {
    @Autowired MockMvc mvc;
    @MockBean EventService eventService;

    @Test
    void postReturns201() throws Exception {
        EventResponse response = sample();
        when(eventService.createEvent(any())).thenReturn(response);
        mvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source\":\"server-01\",\"eventType\":\"USER_LOGIN\",\"message\":\"ok\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sequenceNumber").value(1))
                .andExpect(jsonPath("$.previousHash").value("GENESIS"));
    }

    @Test
    void validationRejectsBlankSource() throws Exception {
        mvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source\":\"   \",\"eventType\":\"USER_LOGIN\",\"message\":\"ok\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.source").exists());
    }

    @Test
    void unknownEventTypeReturns400() throws Exception {
        mvc.perform(post("/api/v1/events").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"source\":\"server-01\",\"eventType\":\"NOT_REAL\",\"message\":\"ok\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAndNotFoundBehaveCorrectly() throws Exception {
        when(eventService.getAllEvents()).thenReturn(List.of(sample()));
        when(eventService.getEventBySequenceNumber(99L)).thenThrow(new EventNotFoundException(99L));
        mvc.perform(get("/api/v1/events")).andExpect(status().isOk()).andExpect(jsonPath("$[0].sequenceNumber").value(1));
        mvc.perform(get("/api/v1/events/99")).andExpect(status().isNotFound());
    }

    private EventResponse sample() {
        return new EventResponse(1L, 1L, Instant.parse("2026-08-11T15:30:00Z"), "server-01",
                EventType.USER_LOGIN, "ok", "GENESIS", "a".repeat(64));
    }
}
