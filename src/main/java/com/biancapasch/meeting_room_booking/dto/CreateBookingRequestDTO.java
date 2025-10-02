package com.biancapasch.meeting_room_booking.dto;

import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.domain.UserEntity;

import java.time.LocalDateTime;

public record CreateBookingRequestDTO(
        MeetingRoomEntity meetingRoom,
        UserEntity user,
        Integer numberOfPeople,
        LocalDateTime startTime,
        LocalDateTime endTime
) {

}
