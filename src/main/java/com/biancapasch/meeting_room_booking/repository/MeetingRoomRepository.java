package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MeetingRoomRepository extends JpaRepository<MeetingRoomEntity, Long> {
}
