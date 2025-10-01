package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class BookingRoomService {

    private MeetingRoomEntity meetingRoomEntity;

}
