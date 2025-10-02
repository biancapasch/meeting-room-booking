package com.biancapasch.meeting_room_booking.dto;

import com.biancapasch.meeting_room_booking.domain.enums.MeetingRoomStatus;

public record MeetingRoomResponseDTO(
        Long id,
        Long code,
        String name,
        Integer capacity,
        MeetingRoomStatus meetingRoomStatus
) {
}
