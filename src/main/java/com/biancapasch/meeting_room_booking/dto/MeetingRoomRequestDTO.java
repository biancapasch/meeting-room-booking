package com.biancapasch.meeting_room_booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MeetingRoomRequestDTO(
        @NotNull @Positive
        Long code,

        @NotBlank
        String name,

        @NotNull @Positive
        Integer capacity
) {
}
