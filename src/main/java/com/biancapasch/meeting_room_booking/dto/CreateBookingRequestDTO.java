package com.biancapasch.meeting_room_booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

public record CreateBookingRequestDTO(
        @NotNull
        Long meetingRoomCode,

        @NotNull
        Long userId,

        @NotNull @Positive
        Integer numberOfPeople,

        @NotNull @FutureOrPresent
        OffsetDateTime startTime,

        @NotNull @Future
        OffsetDateTime endTime
) {

}
