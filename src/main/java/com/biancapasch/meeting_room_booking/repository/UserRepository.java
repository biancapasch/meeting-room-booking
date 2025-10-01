package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
}
