package com.biancapasch.meeting_room_booking.exception;

public class InactiveMeetingRoomException extends RuntimeException {
    public InactiveMeetingRoomException(String message) {
        super(message);
    }
}
