package com.sentinelledger.dto;

import com.sentinelledger.enums.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record CreateEventRequest(

        @NotBlank(message = "source must not be blank")
        @Size(max = 100, message = "source must not exceed 100 characters")
        String source,

        @NotNull(message = "eventType must not be null")
        EventType eventType,

        @NotBlank(message = "message must not be blank")
        @Size(max = 2000, message = "message must not exceed 2000 characters")
        String message
) {
}
