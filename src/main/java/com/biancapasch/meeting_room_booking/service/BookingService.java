package com.biancapasch.meeting_room_booking.service;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.domain.enums.BookingStatus;
import com.biancapasch.meeting_room_booking.dto.BookingResponseDTO;
import com.biancapasch.meeting_room_booking.dto.CreateBookingRequestDTO;
import com.biancapasch.meeting_room_booking.exception.BookingNotFoundException;
import com.biancapasch.meeting_room_booking.repository.BookingRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;

    private final UserService userService;

    private final MeetingRoomService meetingRoomService;

    public BookingResponseDTO create(CreateBookingRequestDTO createBookingRequestDTO) {
        UserEntity userEntity = userService.findById(createBookingRequestDTO.userId());

        MeetingRoomEntity meetingRoomEntity = meetingRoomService.findByCode(createBookingRequestDTO.meetingRoomCode());

        BookingEntity bookingEntity = toEntity(createBookingRequestDTO, meetingRoomEntity, userEntity);

        bookingRepository.save(bookingEntity);

        return toResponse(bookingEntity);
    }

    @Transactional
    public void cancel(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Reserva não encontrada"));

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

}
