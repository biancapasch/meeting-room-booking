package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.domain.enums.MeetingRoomStatus;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomRequestDTO;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomResponseDTO;
import com.biancapasch.meeting_room_booking.dto.UserResponseDTO;
import com.biancapasch.meeting_room_booking.exception.MeetingRoomNotFoundException;
import com.biancapasch.meeting_room_booking.repository.MeetingRoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MeetingRoomServiceTest {

    private MeetingRoomRepository meetingRoomRepository;
    private MeetingRoomService meetingRoomService;


    @BeforeEach
    void setup() {
        meetingRoomRepository = Mockito.mock(MeetingRoomRepository.class);

        meetingRoomService = new MeetingRoomService(meetingRoomRepository);
    }

    @Test
    void shouldCreateMeetingRoomSuccessfully() {
        MeetingRoomRequestDTO dto = new MeetingRoomRequestDTO(1L, "Sala de estudos", 88);

        ArgumentCaptor<MeetingRoomEntity> captor = ArgumentCaptor.forClass(MeetingRoomEntity.class);

        MeetingRoomEntity saved = new MeetingRoomEntity(
                23L,
                1L,
                "Sala de estudos",
                88,
                MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(),
                null);

        when(meetingRoomRepository.save(any(MeetingRoomEntity.class))).thenReturn(saved);

        MeetingRoomResponseDTO response = meetingRoomService.createMeetingRoom(dto);

        verify(meetingRoomRepository, times(1)).save(captor.capture());
        MeetingRoomEntity toSave = captor.getValue();

        assertThat(toSave.getName()).isEqualTo(dto.name());
        assertThat(toSave.getCode()).isEqualTo(dto.code());
        assertThat(toSave.getCapacity()).isEqualTo(dto.capacity());

        assertThat(response.code()).isEqualTo(saved.getCode());
        assertThat(response.name()).isEqualTo(saved.getName());
        assertThat(response.capacity()).isEqualTo(saved.getCapacity());
    }

    @Test
    void shouldGetMeetingRoomsListSuccessfully() {
        MeetingRoomEntity mr1 = new MeetingRoomEntity(1l,
                44L,
                "Sala de estudos",
                87,
                MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(),
                null);

        MeetingRoomEntity mr2 = new MeetingRoomEntity(2l,
                45L,
                "Sala de reuniões",
                87,
                MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(),
                null);

        MeetingRoomEntity mr3 = new MeetingRoomEntity(3l,
                46L,
                "Sala de conferência",
                87,
                MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(),
                null);

        when(meetingRoomRepository.findAll()).thenReturn(List.of(mr1, mr2, mr3));

       List<MeetingRoomResponseDTO> result =  meetingRoomService.getMeetingRoomsList();

        assertThat(result).hasSize(3);
        assertThat(result)
                .extracting(
                        MeetingRoomResponseDTO::id,
                        MeetingRoomResponseDTO::code,
                        MeetingRoomResponseDTO::name,
                        MeetingRoomResponseDTO::capacity,
                        MeetingRoomResponseDTO::meetingRoomStatus)
                .containsExactlyInAnyOrder(
                        tuple(1L, 44L, "Sala de estudos",  87, MeetingRoomStatus.ACTIVE),
                        tuple(2L, 45L, "Sala de reuniões", 87, MeetingRoomStatus.ACTIVE),
                        tuple(3L, 46L, "Sala de conferência", 87, MeetingRoomStatus.ACTIVE)
                );

        verify(meetingRoomRepository, times(1)).findAll();
    }

    @Test
    void shouldFindMeetingRoomByCodeSuccessfully() {
        Long code = 101L;

        MeetingRoomEntity entity = new MeetingRoomEntity(
                23L, code, "Sala de estudos", 88, MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(), null
        );

        when(meetingRoomRepository.findByCode(code)).thenReturn(Optional.of(entity));

        MeetingRoomEntity result = meetingRoomService.findByCode(code);

        assertThat(result).isSameAs(entity);
        verify(meetingRoomRepository, times(1)).findByCode(code);
        verifyNoMoreInteractions(meetingRoomRepository);
    }

    @Test
    void findByCodeShouldThrowMeetingRoomNotFoundWhenCodeDoesNotExist() {
        Long code = 999L;

        when(meetingRoomRepository.findByCode(code)).thenReturn(Optional.empty());

        MeetingRoomNotFoundException ex =
                assertThrows(MeetingRoomNotFoundException.class, () -> meetingRoomService.findByCode(code));
        assertThat(ex.getMessage()).contains("código " + code);

        verify(meetingRoomRepository, times(1)).findByCode(code);
        verifyNoMoreInteractions(meetingRoomRepository);
    }

    @Test
    void shouldReturnMeetingRoomByCode() {
        Long code = 101L;

        MeetingRoomEntity entity = new MeetingRoomEntity(
                23L, code, "Sala de estudos", 88, MeetingRoomStatus.ACTIVE,
                OffsetDateTime.now(), null
        );

        when(meetingRoomRepository.findByCode(code)).thenReturn(Optional.of(entity));

        MeetingRoomResponseDTO dto = meetingRoomService.getByCode(code);

        assertThat(dto.id()).isEqualTo(23L);
        assertThat(dto.code()).isEqualTo(101L);
        assertThat(dto.name()).isEqualTo("Sala de estudos");
        assertThat(dto.capacity()).isEqualTo(88);
        assertThat(dto.meetingRoomStatus()).isEqualTo(MeetingRoomStatus.ACTIVE);

        verify(meetingRoomRepository, times(1)).findByCode(code);
        verifyNoMoreInteractions(meetingRoomRepository);
    }
}
