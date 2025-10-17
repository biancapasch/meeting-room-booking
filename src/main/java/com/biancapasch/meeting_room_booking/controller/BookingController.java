package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.dto.BookingResponseDTO;
import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.service.BookingService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

@RestController
@AllArgsConstructor
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(@RequestBody @Valid CreateBookingRequestDTO createBookingRequestDTO) {
        BookingResponseDTO bookingResponseDTO = bookingService.create(createBookingRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(bookingResponseDTO);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<String> cancelBooking(@PathVariable Long id) {

        bookingService.cancel(id);

        return ResponseEntity.ok("Agendamento com id %d cancelado com sucesso".formatted(id));
    }

    @GetMapping
    public ResponseEntity<Page<BookingResponseDTO>> listByRoomAndWindow(
            @RequestParam("roomCode") Long roomCode,
            @RequestParam("from") OffsetDateTime from,
            @RequestParam("to") OffsetDateTime to,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        Page<BookingResponseDTO> response =
                bookingService.listByRoomCodeAndWindow(roomCode, from, to, page, size);

        return ResponseEntity.ok(response);
    }
}
