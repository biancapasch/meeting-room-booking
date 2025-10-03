package com.biancapasch.meeting_room_booking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND) //TODO criar exception handler
public class MeetingRoomNotFoundException extends RuntimeException {

    public MeetingRoomNotFoundException(String message) {
        super(message);
    }
}
