package com.biancapasch.meeting_room_booking.exception;

public class MeetingRoomNotFoundException extends RuntimeException {

    public MeetingRoomNotFoundException(String message) {
        super(message);
    }
}
