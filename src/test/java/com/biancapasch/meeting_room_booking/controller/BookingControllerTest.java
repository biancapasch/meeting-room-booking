package com.biancapasch.meeting_room_booking.controller;

import com.biancapasch.meeting_room_booking.domain.enums.BookingStatus;
import com.biancapasch.meeting_room_booking.dto.BookingResponseDTO;
import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.exception.ApiExceptionHandler;
import com.biancapasch.meeting_room_booking.exception.BookingNotFoundException;
import com.biancapasch.meeting_room_booking.service.BookingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class BookingControllerTest {

    private MockMvc mockMvc;
    private BookingService bookingService;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        bookingService = Mockito.mock(BookingService.class);

        objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .build();
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        BookingController controller = new BookingController(bookingService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new ApiExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void shouldCreateBookingAndReturn201() throws Exception {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime end   = start.plusHours(1);

        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        BookingResponseDTO resp = new BookingResponseDTO(
                99L,
                1L,
                101L,
                5L,
                4,
                BookingStatus.ACTIVE,
                start, end
        );

        Mockito.when(bookingService.create(any(CreateBookingRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/api/v1/bookings")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.meetingRoomCode").value(101))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void shouldCreateBookingAndReturn409WhenOverlap() throws Exception {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime end   = start.plusHours(1);
        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        Mockito.when(bookingService.create(any(CreateBookingRequestDTO.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Conflito de horário"));

        mockMvc.perform(post("/api/v1/bookings")
                        .contextPath("/api/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldCancelBookingAndReturn200() throws Exception {
        Mockito.doNothing().when(bookingService).cancel(55L);

        mockMvc.perform(post("/api/v1/bookings/{id}/cancel", 55L)
                .contextPath("/api/v1")
                )
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("55")));
    }

    @Test
    void shouldCancelBookingAndReturn404WhenNotFound() throws Exception {
        Mockito.doThrow(new BookingNotFoundException("Reserva não encontrada"))
                .when(bookingService).cancel(999L);

        mockMvc.perform(post("/api/v1/bookings/{id}/cancel", 999L)
                .contextPath("/api/v1")
                )
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListByRoomAndWindowAndReturn200WithPage() throws Exception {
        OffsetDateTime from = OffsetDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime to   = from.plusHours(3);

        BookingResponseDTO b1 = new BookingResponseDTO(
                10L, 1L, 101L, 5L, 4, BookingStatus.ACTIVE,
                from.plusHours(1), from.plusHours(2)
        );

        Page<BookingResponseDTO> page = new PageImpl<>(List.of(b1), PageRequest.of(0, 20), 1);

        Mockito.when(bookingService.listByRoomCodeAndWindow(101L, from, to, 0, 20))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/bookings")
                        .contextPath("/api/v1")
                        .param("roomCode", "101")
                        .param("from", from.toString()) // ISO-8601
                        .param("to", to.toString())     // ISO-8601
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].meetingRoomCode").value(101));
    }
}
