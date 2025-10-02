package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.service.BookingRoomService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class BookingController {

    private final BookingRoomService bookingRoomService;

    @PostMapping
    public void createBooking(CreateBookingRequestDTO createBookingRequestDTO) {


    }
}
