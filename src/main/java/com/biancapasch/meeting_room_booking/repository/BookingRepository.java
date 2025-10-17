package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;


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
    boolean existsOverlap(@Param("roomId") Long roomId,
                          @Param("start") OffsetDateTime start,
                          @Param("end") OffsetDateTime end);

    @EntityGraph(attributePaths = {"meetingRoom", "user"})
    @Query("""
  select b
  from BookingEntity b
  where b.meetingRoom.code = :roomCode
    and b.status <> com.biancapasch.meeting_room_booking.domain.enums.BookingStatus.CANCELLED
    and b.endTime   > :from
    and b.startTime < :to
""")
    Page<BookingEntity> findPageByRoomCodeAndWindow(@Param("roomCode") Long roomCode,
                                                    @Param("from")    OffsetDateTime from,
                                                    @Param("to")      OffsetDateTime to,
                                                    Pageable pageable);

}

