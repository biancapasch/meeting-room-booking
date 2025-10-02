package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

}
