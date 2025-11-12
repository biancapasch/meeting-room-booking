package com.biancapasch.meeting_room_booking.repository;

import com.biancapasch.meeting_room_booking.domain.BookingEntity;
import com.biancapasch.meeting_room_booking.domain.MeetingRoomEntity;
import com.biancapasch.meeting_room_booking.domain.UserEntity;
import com.biancapasch.meeting_room_booking.domain.enums.BookingStatus;
import com.biancapasch.meeting_room_booking.domain.enums.MeetingRoomStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DataJpaTest
public class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MeetingRoomRepository meetingRoomRepository;

    @Autowired
    private UserRepository userRepository;

    private MeetingRoomEntity newRoom(Long code) {
        var now = OffsetDateTime.now();
        var r = new MeetingRoomEntity(null, code, "Sala " + code, 10, MeetingRoomStatus.ACTIVE, now, now);
        return meetingRoomRepository.save(r);
    }

    private UserEntity newUser(String name, String email) {
        var u = new UserEntity();
        u.setName(name);
        u.setEmail(email);
        return userRepository.save(u);
    }

    private BookingEntity newBooking(MeetingRoomEntity room, UserEntity user,
                                     OffsetDateTime start, OffsetDateTime end, BookingStatus status) {
        var b = new BookingEntity();
        b.setMeetingRoom(room);
        b.setUser(user);
        b.setStartTime(start);
        b.setEndTime(end);
        b.setNumberOfPeople(2);
        b.setStatus(status);
        return bookingRepository.save(b);
    }

    @Test
    void shouldReturnTrueWhenIntervalsOverlapInside() {
        var room = newRoom(100L);
        var u = newUser("Bianca", "bianca@me.com");

        var s1 = OffsetDateTime.now().plusHours(1);
        var e1 = s1.plusHours(2);
        newBooking(room, u, s1, e1, BookingStatus.ACTIVE);

        var ns = s1.plusMinutes(30);
        var ne = ns.plusHours(1);

        boolean conflict = bookingRepository.existsOverlap(room.getId(), ns, ne);
        assertThat(conflict).isTrue();
    }

    @Test
    void shouldReturnFalseWhenBackToBackNoOverlapByRule() {
        var room = newRoom(101L);
        var u = newUser("B", "b@me.com");

        var s1 = OffsetDateTime.now().plusHours(2);
        var e1 = s1.plusHours(2);
        newBooking(room, u, s1, e1, BookingStatus.ACTIVE);

        var ns = e1;
        var ne = ns.plusHours(1);

        boolean conflict = bookingRepository.existsOverlap(room.getId(), ns, ne);
        assertThat(conflict).isFalse();
    }

    @Test
    void shouldReturnFalseWhenDifferentRoom() {
        var r1 = newRoom(200L);
        var r2 = newRoom(201L);
        var u = newUser("C", "c@me.com");

        var s1 = OffsetDateTime.now().plusHours(3);
        var e1 = s1.plusHours(1);
        newBooking(r1, u, s1, e1, BookingStatus.ACTIVE);

        boolean conflict = bookingRepository.existsOverlap(r2.getId(), s1.plusMinutes(10), e1.plusMinutes(10));
        assertThat(conflict).isFalse();
    }

    @Test
    void shouldIgnoreCancelledBookingsWhenCheckingOverlap() {
        var room = newRoom(300L);
        var u = newUser("D", "d@me.com");

        var s1 = OffsetDateTime.now().plusHours(4);
        var e1 = s1.plusHours(2);
        newBooking(room, u, s1, e1, BookingStatus.CANCELLED);

        boolean conflict = bookingRepository.existsOverlap(room.getId(), s1.plusMinutes(30), e1.minusMinutes(30));
        assertThat(conflict).isFalse();
    }

    @Test
    void shouldReturnOnlyBookingsWithinRoomAndWindow() {
        var r1 = newRoom(400L);
        var r2 = newRoom(401L);
        var u = newUser("E", "e@me.com");

        var base = OffsetDateTime.now().plusDays(1);

        var b1 = newBooking(r1, u, base.plusHours(1), base.plusHours(2), BookingStatus.ACTIVE);
        var b2 = newBooking(r1, u, base.plusHours(3), base.plusHours(4), BookingStatus.ACTIVE);
        newBooking(r2, u, base.plusHours(2), base.plusHours(3), BookingStatus.ACTIVE);

        var from = base;
        var to = base.plusHours(5);

        Page<BookingEntity> page = bookingRepository.findPageByRoomCodeAndWindow(
                r1.getCode(), from, to, PageRequest.of(0, 10)
        );

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(BookingEntity::getId)
                .containsExactlyInAnyOrder(b1.getId(), b2.getId());
    }

    @Test
    void shouldSupportPagination_whenMultipleBookingsExist() {
        var r = newRoom(600L);
        var u = newUser("G", "g@me.com");
        var base = OffsetDateTime.now().plusDays(3);

        newBooking(r, u, base.plusHours(1), base.plusHours(2), BookingStatus.ACTIVE);
        newBooking(r, u, base.plusHours(2), base.plusHours(3), BookingStatus.ACTIVE);
        newBooking(r, u, base.plusHours(3), base.plusHours(4), BookingStatus.ACTIVE);

        var from = base;
        var to = base.plusHours(5);

        var p0 = bookingRepository.findPageByRoomCodeAndWindow(r.getCode(), from, to, PageRequest.of(0, 2));
        var p1 = bookingRepository.findPageByRoomCodeAndWindow(r.getCode(), from, to, PageRequest.of(1, 2));

        assertThat(p0.getNumberOfElements()).isEqualTo(2);
        assertThat(p1.getNumberOfElements()).isEqualTo(1);
        assertThat(p0.getTotalElements()).isEqualTo(3);
        assertThat(p0.getTotalPages()).isEqualTo(2);
    }

    @Test
    void shouldReturnEmptyPageWhenNoBookingsMatch() {
        var r = newRoom(700L);

        Page<BookingEntity> page = bookingRepository.findPageByRoomCodeAndWindow(
                r.getCode(),
                OffsetDateTime.now().plusYears(1),
                OffsetDateTime.now().plusYears(1).plusDays(1),
                PageRequest.of(0, 10)
        );

        assertThat(page).isNotNull();
        assertThat(page.getTotalElements()).isZero();
        assertThat(page.getContent()).isEmpty();
    }

}
