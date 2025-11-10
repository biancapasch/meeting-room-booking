package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.domain.enums.BookingStatus;
import com.biancapasch.meeting_room_booking.domain.enums.MeetingRoomStatus;
import com.biancapasch.meeting_room_booking.dto.BookingResponseDTO;
import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.exception.BookingNotFoundException;
import com.biancapasch.meeting_room_booking.exception.InactiveMeetingRoomException;
import com.biancapasch.meeting_room_booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    private BookingRepository bookingRepository;
    private UserService userService;
    private MeetingRoomService meetingRoomService;

    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        bookingRepository = Mockito.mock(BookingRepository.class);
        userService = Mockito.mock(UserService.class);
        meetingRoomService = Mockito.mock(MeetingRoomService.class);

        bookingService = new BookingService(bookingRepository, userService, meetingRoomService);
    }

    private static UserEntity user(Long id) {
        UserEntity u = new UserEntity();
        u.setId(id);
        u.setName("User " + id);
        u.setEmail("user" + id + "@mail.com");
        return u;
    }

    private static MeetingRoomEntity room(Long id, Long code, MeetingRoomStatus status) {
        MeetingRoomEntity r = new MeetingRoomEntity();
        r.setId(id);
        r.setCode(code);
        r.setName("Sala " + code);
        r.setCapacity(10);
        r.setStatus(status);
        return r;
    }

    @Test
    void shouldCreateBookingSuccessfullyAndReturnDTO() {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime end   = start.plusHours(1);

        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        when(userService.findById(5L)).thenReturn(user(5L));
        when(meetingRoomService.findByCode(101L)).thenReturn(room(1L, 101L, MeetingRoomStatus.ACTIVE));
        when(bookingRepository.existsOverlap(1L, start, end)).thenReturn(false);

        when(bookingRepository.save(any(BookingEntity.class))).thenAnswer(inv -> {
            BookingEntity b = inv.getArgument(0);
            b.setId(42L);
            return b;
        });

        BookingResponseDTO dto = bookingService.create(req);

        assertThat(dto.id()).isEqualTo(42L);
        assertThat(dto.meetingRoomId()).isEqualTo(1L);
        assertThat(dto.meetingRoomCode()).isEqualTo(101L);
        assertThat(dto.userId()).isEqualTo(5L);
        assertThat(dto.numberOfPeople()).isEqualTo(4);
        assertThat(dto.status()).isEqualTo(BookingStatus.ACTIVE);
        assertThat(dto.startTime()).isEqualTo(start);
        assertThat(dto.endTime()).isEqualTo(end);

        ArgumentCaptor<BookingEntity> captor = ArgumentCaptor.forClass(BookingEntity.class);
        verify(bookingRepository).save(captor.capture());
        BookingEntity salvo = captor.getValue();
        assertThat(salvo.getMeetingRoom().getId()).isEqualTo(1L);
        assertThat(salvo.getUser().getId()).isEqualTo(5L);
        assertThat(salvo.getStatus()).isEqualTo(BookingStatus.ACTIVE);
    }

    @Test
    void shouldThrowBAD_REQUESTWhenEndBeforeStart() {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1);
        OffsetDateTime end   = start;

        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> bookingService.create(req));
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(bookingRepository);
    }

    @Test
    void shouldThrowInactiveMeetingRoomWhenMeetingRoomIsInactive() {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1);
        OffsetDateTime end   = start.plusHours(1);
        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        when(userService.findById(5L)).thenReturn(user(5L));
        when(meetingRoomService.findByCode(101L)).thenReturn(room(1L, 101L, MeetingRoomStatus.INACTIVE));

        assertThrows(InactiveMeetingRoomException.class, () -> bookingService.create(req));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldThrow409ConflictWhenOverlappingBooking() {
        OffsetDateTime start = OffsetDateTime.now().plusDays(1);
        OffsetDateTime end   = start.plusHours(1);
        CreateBookingRequestDTO req = new CreateBookingRequestDTO(101L, 5L, 4, start, end);

        when(userService.findById(5L)).thenReturn(user(5L));
        when(meetingRoomService.findByCode(101L)).thenReturn(room(1L, 101L, MeetingRoomStatus.ACTIVE));
        when(bookingRepository.existsOverlap(1L, start, end)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> bookingService.create(req));
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void shouldCancelFutureBooking() {
        OffsetDateTime future = OffsetDateTime.now().plusDays(1);

        BookingEntity entity = new BookingEntity();
        entity.setId(99L);
        entity.setStatus(BookingStatus.ACTIVE);
        entity.setStartTime(future);
        entity.setEndTime(future.plusHours(1));

        when(bookingRepository.findById(99L)).thenReturn(Optional.of(entity));

        bookingService.cancel(99L);

        assertThat(entity.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        verify(bookingRepository).save(entity);
    }

    @Test
    void shouldNotPersistWhenBookingIsAlreadyCancelled() {
        OffsetDateTime future = OffsetDateTime.now().plusDays(1);

        BookingEntity entity = new BookingEntity();
        entity.setId(77L);
        entity.setStatus(BookingStatus.CANCELLED);
        entity.setStartTime(future);
        entity.setEndTime(future.plusHours(1));

        when(bookingRepository.findById(77L)).thenReturn(Optional.of(entity));

        bookingService.cancel(77L);

        verify(bookingRepository, never()).save(any());
        assertThat(entity.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void shouldReturnConflictWhenBookingHasStarted() {
        OffsetDateTime past = OffsetDateTime.now().minusMinutes(5);

        BookingEntity entity = new BookingEntity();
        entity.setId(55L);
        entity.setStatus(BookingStatus.ACTIVE);
        entity.setStartTime(past);
        entity.setEndTime(past.plusHours(1));

        when(bookingRepository.findById(55L)).thenReturn(Optional.of(entity));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> bookingService.cancel(55L));
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void cancel_shouldThrowNotFoundWhenNonExistent() {
        when(bookingRepository.findById(123L)).thenReturn(Optional.empty());
        assertThrows(BookingNotFoundException.class, () -> bookingService.cancel(123L));
    }

    @Test
    void shouldReturnMappedPageWhenListingByRoomAndWindow() {
        Long roomCode = 101L;
        OffsetDateTime from = OffsetDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        OffsetDateTime to   = from.plusHours(3);

        MeetingRoomEntity m = room(1L, roomCode, MeetingRoomStatus.ACTIVE);
        UserEntity u = user(5L);
        BookingEntity b = new BookingEntity();
        b.setId(10L);
        b.setMeetingRoom(m);
        b.setUser(u);
        b.setStatus(BookingStatus.ACTIVE);
        b.setNumberOfPeople(4);
        b.setStartTime(from.plusHours(1));
        b.setEndTime(from.plusHours(2));

        Page<BookingEntity> page = new PageImpl<>(List.of(b), PageRequest.of(0, 20), 1);

        when(bookingRepository.findPageByRoomCodeAndWindow(eq(roomCode), eq(from), eq(to), any(Pageable.class)))
                .thenReturn(page);

        Page<BookingResponseDTO> result = bookingService.listByRoomCodeAndWindow(roomCode, from, to, 0, 20);

        assertThat(result.getTotalElements()).isEqualTo(1);
        BookingResponseDTO dto = result.getContent().get(0);
        assertThat(dto.id()).isEqualTo(10L);
        assertThat(dto.meetingRoomCode()).isEqualTo(roomCode);
        assertThat(dto.userId()).isEqualTo(5L);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookingRepository).findPageByRoomCodeAndWindow(eq(roomCode), eq(from), eq(to), pageableCaptor.capture());
        Pageable pageable = pageableCaptor.getValue();
        assertThat(pageable.getPageNumber()).isEqualTo(0);
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort().getOrderFor("startTime")).isNotNull();
        assertThat(pageable.getSort().getOrderFor("startTime").getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldThrowBadRequestWhenFromOrToIsNullOnList() {
        OffsetDateTime from = OffsetDateTime.now().plusDays(1);
        OffsetDateTime to   = from.plusHours(2);

        assertThrows(ResponseStatusException.class,
                () -> bookingService.listByRoomCodeAndWindow(101L, null, to, 0, 20));

        assertThrows(ResponseStatusException.class,
                () -> bookingService.listByRoomCodeAndWindow(101L, from, null, 0, 20));
    }

    @Test
    void shouldThrowBadRequestWhenFromIsNotBeforeToOnList() {
        OffsetDateTime from = OffsetDateTime.now().plusDays(1);
        OffsetDateTime to   = from.minusHours(1); // inválido

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> bookingService.listByRoomCodeAndWindow(101L, from, to, 0, 20));
        assertThat(ex.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
