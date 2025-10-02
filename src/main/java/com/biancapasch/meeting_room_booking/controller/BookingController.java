package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.BookingResponseDTO;
import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingRoomService;

    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(@RequestBody @Valid CreateBookingRequestDTO createBookingRequestDTO) {
        BookingResponseDTO bookingResponseDTO = bookingRoomService.createBooking(createBookingRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(bookingResponseDTO);
    }
}
