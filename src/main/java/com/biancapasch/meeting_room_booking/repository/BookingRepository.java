package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    @Query("""
  select (count(b) > 0)
  from BookingEntity b
  where b.meetingRoom.id = :roomId
    and b.status = com.biancapasch.meeting_room_booking.domain.enums.BookingStatus.ACTIVE
    and b.startTime < :end
    and b.endTime   > :start
""")
    boolean existsOverlap(Long roomId, OffsetDateTime start, OffsetDateTime end);
}

