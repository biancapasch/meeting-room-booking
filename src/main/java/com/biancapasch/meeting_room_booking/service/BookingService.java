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
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
@AllArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final MeetingRoomService meetingRoomService;

    public BookingResponseDTO create(CreateBookingRequestDTO dto) {

        if (dto.startTime() == null || dto.endTime() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Parâmetros 'startTime' e 'endTime' são obrigatórios");
        }
        if (!dto.startTime().isBefore(dto.endTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "startTime deve ser anterior a endTime");
        }

        UserEntity userEntity = userService.findById(dto.userId());
        MeetingRoomEntity meetingRoomEntity = meetingRoomService.findByCode(dto.meetingRoomCode());

        if (meetingRoomEntity.getStatus() == MeetingRoomStatus.INACTIVE) {
            throw new InactiveMeetingRoomException("Sala não pode estar inativa");
        }

        boolean conflict = bookingRepository.existsOverlap(
                meetingRoomEntity.getId(), dto.startTime(), dto.endTime()
        );
        if (conflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Conflito de horário: já existe reserva ativa que se sobrepõe ao intervalo solicitado (regra [start,end))."
            );
        }

        BookingEntity bookingEntity = toEntity(dto, meetingRoomEntity, userEntity);
        bookingRepository.save(bookingEntity);
        return toResponse(bookingEntity);
    }


    @Transactional
    public void cancel(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Reserva não encontrada"));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        if (booking.getStartTime().isBefore(OffsetDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Não é possível cancelar reserva já iniciada");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }

    private BookingEntity toEntity(CreateBookingRequestDTO createBookingRequestDTO, MeetingRoomEntity meetingRoomEntity, UserEntity userEntity) {
        BookingEntity bookingEntity = new BookingEntity();

        bookingEntity.setMeetingRoom(meetingRoomEntity);
        bookingEntity.setStatus(BookingStatus.ACTIVE);
        bookingEntity.setNumberOfPeople(createBookingRequestDTO.numberOfPeople());
        bookingEntity.setStartTime(createBookingRequestDTO.startTime());
        bookingEntity.setEndTime(createBookingRequestDTO.endTime());
        bookingEntity.setUser(userEntity);

        return bookingEntity;
    }

    private BookingResponseDTO toResponse(BookingEntity bookingEntity) {
        return new BookingResponseDTO(
                bookingEntity.getId(),
                bookingEntity.getMeetingRoom().getId(),
                bookingEntity.getMeetingRoom().getCode(),
                bookingEntity.getUser().getId(),
                bookingEntity.getNumberOfPeople(),
                bookingEntity.getStatus(),
                bookingEntity.getStartTime(),
                bookingEntity.getEndTime());
    }

    @Transactional(readOnly = true)
    public Page<BookingResponseDTO> listByRoomCodeAndWindow(Long roomCode,
                                                            OffsetDateTime from,
                                                            OffsetDateTime to,
                                                            int page,
                                                            int size) {
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Parâmetros 'from' e 'to' são obrigatórios");
        }
        if (!from.isBefore(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' deve ser anterior a 'to'");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").ascending());

        Page<BookingEntity> result =
                bookingRepository.findPageByRoomCodeAndWindow(roomCode, from, to, pageable);

        return result.map(this::toResponse);
    }

}
