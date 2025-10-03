package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomRequestDTO;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomResponseDTO;
import com.biancapasch.meeting_room_booking.exception.MeetingRoomNotFoundException;
import com.biancapasch.meeting_room_booking.repository.MeetingRoomRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class MeetingRoomService {

    private final MeetingRoomRepository meetingRoomRepository;

    public MeetingRoomResponseDTO createMeetingRoom(MeetingRoomRequestDTO meetingRoomRequestDTO) {
        MeetingRoomEntity meetingRoomEntity = toEntity(meetingRoomRequestDTO);
        MeetingRoomEntity saved = meetingRoomRepository.save(meetingRoomEntity);

        return toResponse(saved);
    }

    public List<MeetingRoomResponseDTO> getMeetingRoomsList() {
        return meetingRoomRepository.findAll().stream()
                .map(u -> new MeetingRoomResponseDTO(
                        u.getId(), u.getCode(), u.getName(), u.getCapacity(), u.getStatus()))
                .toList();
    }

    public MeetingRoomEntity findByCode(final Long code) {
        return meetingRoomRepository.findByCode(code)
                .orElseThrow(() -> new MeetingRoomNotFoundException("Sala com o código " + code + " não encontrada."));
    }

    public MeetingRoomResponseDTO getByCode(Long code) {
        MeetingRoomEntity entity = findByCode(code);
        return toResponse(entity);
    }

    private MeetingRoomEntity toEntity(MeetingRoomRequestDTO meetingRoomRequestDTO) {
        MeetingRoomEntity meetingRoomEntity = new MeetingRoomEntity();
        meetingRoomEntity.setCode(meetingRoomRequestDTO.code());
        meetingRoomEntity.setName(meetingRoomRequestDTO.name());
        meetingRoomEntity.setCapacity(meetingRoomRequestDTO.capacity());

        return meetingRoomEntity;
    }

    private MeetingRoomResponseDTO toResponse(MeetingRoomEntity meetingRoomEntity) {
        return new MeetingRoomResponseDTO(
                meetingRoomEntity.getId(),
                meetingRoomEntity.getCode(),
                meetingRoomEntity.getName(),
                meetingRoomEntity.getCapacity(),
                meetingRoomEntity.getStatus());
    }
}
