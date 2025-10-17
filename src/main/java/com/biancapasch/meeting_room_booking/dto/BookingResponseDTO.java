package com.biancapasch.meeting_room_booking.dto;

import com.biancapasch.meeting_room_booking.domain.enums.BookingStatus;
import java.time.OffsetDateTime;

public record BookingResponseDTO(
        Long id,
        Long meetingRoomId,
        Long meetingRoomCode,
        Long userId,
        Integer numberOfPeople,
        BookingStatus status,
        OffsetDateTime startTime,
        OffsetDateTime endTime
) {}
