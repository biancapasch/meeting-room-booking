package com.biancapasch.meeting_room_booking.controller;
import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomRequestDTO;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomResponseDTO;
import com.biancapasch.meeting_room_booking.service.MeetingRoomService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/meeting-rooms")
@AllArgsConstructor
public class MeetingRoomController {

    private final MeetingRoomService meetingRoomService;

    @PostMapping
    public ResponseEntity<MeetingRoomResponseDTO> createMeetingRoom(
            @RequestBody @Valid MeetingRoomRequestDTO meetingRoomRequestDTO) {

        MeetingRoomResponseDTO response = meetingRoomService.createMeetingRoom(meetingRoomRequestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MeetingRoomResponseDTO>> findAllMeetingRooms() {
        List<MeetingRoomResponseDTO> response = meetingRoomService.getMeetingRoomsList();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{code}")
    public ResponseEntity<MeetingRoomResponseDTO> findByCode(@PathVariable Long code) {
        return ResponseEntity.ok(meetingRoomService.getByCode(code));
    }


}
