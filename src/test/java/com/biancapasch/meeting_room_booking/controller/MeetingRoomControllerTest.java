package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.domain.enums.MeetingRoomStatus;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomRequestDTO;
import com.biancapasch.meeting_room_booking.dto.MeetingRoomResponseDTO;
import com.biancapasch.meeting_room_booking.exception.ApiExceptionHandler;
import com.biancapasch.meeting_room_booking.exception.MeetingRoomNotFoundException;
import com.biancapasch.meeting_room_booking.service.MeetingRoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class MeetingRoomControllerTest {

    private MockMvc mockMvc;
    private MeetingRoomService meetingRoomService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        meetingRoomService = Mockito.mock(MeetingRoomService.class);
        objectMapper = new ObjectMapper();

        MeetingRoomController controller = new MeetingRoomController(meetingRoomService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldCreateMeetingRoomSuccessfully() throws Exception {

        MeetingRoomRequestDTO req = new MeetingRoomRequestDTO(101L, "Sala de reuniões", 40);

        MeetingRoomResponseDTO resp = new MeetingRoomResponseDTO(
                1L,
                101L,
                "Sala de reuniões",
                40,
                MeetingRoomStatus.ACTIVE
        );

        Mockito.when(meetingRoomService.createMeetingRoom(any(MeetingRoomRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/meeting-rooms")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.code").value(101))
                .andExpect(jsonPath("$.name").value("Sala de reuniões"))
                .andExpect(jsonPath("$.capacity").value(40))
                .andExpect(jsonPath("$.meetingRoomStatus").value("ACTIVE"));
    }

    @Test
    void shouldListAllMeetingRooms() throws Exception {

        List<MeetingRoomResponseDTO> resp = List.of(
                new MeetingRoomResponseDTO(1L, 101L, "Sala de reuniões", 40, MeetingRoomStatus.ACTIVE),
                new MeetingRoomResponseDTO(2L, 102L, "Sala de estudos", 37, MeetingRoomStatus.ACTIVE),
                new MeetingRoomResponseDTO(3L, 103L, "Sala de conferência", 58, MeetingRoomStatus.ACTIVE)
        );

        Mockito.when(meetingRoomService.getMeetingRoomsList()).thenReturn(resp);

        mockMvc.perform(get("/api/v1/meeting-rooms").contextPath("/api/v1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value(101))
                .andExpect(jsonPath("$[0].name").value("Sala de reuniões"))
                .andExpect(jsonPath("$[1].code").value(102))
                .andExpect(jsonPath("$[2].code").value(103));
    }

    @Test
    void shouldFindMeetingRoomByCode() throws Exception {

        MeetingRoomResponseDTO resp = new MeetingRoomResponseDTO(
                1L,
                101L,
                "Sala de reuniões",
                40,
                MeetingRoomStatus.ACTIVE
        );

        Mockito.when(meetingRoomService.getByCode(anyLong())).thenReturn(resp);

        mockMvc.perform(get("/api/v1/meeting-rooms/{code}", 101L).contextPath("/api/v1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.code").value(101))
                .andExpect(jsonPath("$.name").value("Sala de reuniões"));
    }

    @Test
    void shouldReturn400WhenBodyIsInvalid() throws Exception {

        MeetingRoomRequestDTO invalid = new MeetingRoomRequestDTO(null, "   ", -1);

        mockMvc.perform(post("/api/v1/meeting-rooms")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenRoomNotFound() throws Exception {
        Mockito.when(meetingRoomService.getByCode(999L))
                .thenThrow(new MeetingRoomNotFoundException("Sala 999 não encontrada"));

        mockMvc.perform(get("/api/v1/meeting-rooms/{code}", 999L).contextPath("/api/v1"))
                .andExpect(status().isNotFound());
    }


}
