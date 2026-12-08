package com.doza.deskbooking.repository;

import com.doza.deskbooking.domain.Booking;
import com.doza.deskbooking.domain.Desk;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
class BookingRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:19");

    @Autowired
    private DeskRepository deskRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Test
    void hasOverlap_returnsFalse_whenHeadFree() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertFalse(bookingRepository.hasOverlap(desk.getId(), at(8), at(9)));
    }

    @Test
    void hasOverlap_returnsFalse_whenHeadCloseFree() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertFalse(bookingRepository.hasOverlap(desk.getId(), at(9), at(10)));
    }

    @Test
    void hasOverlap_returnsTrue_whenHeadOverlaps() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertTrue(bookingRepository.hasOverlap(desk.getId(), at(9), at(11)));
    }

    @Test
    void hasOverlap_returnsTrue_whenInsideOverlaps() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(13)));

        assertTrue(bookingRepository.hasOverlap(desk.getId(), at(11), at(12)));
    }

    @Test
    void hasOverlap_returnsTrue_whenCoverAllOverlaps() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(13)));

        assertTrue(bookingRepository.hasOverlap(desk.getId(), at(9), at(14)));
    }

    @Test
    void hasOverlap_returnsTrue_whenOverlapTail() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertTrue(bookingRepository.hasOverlap(desk.getId(), at(11), at(13)));
    }

    @Test
    void hasOverlap_returnsFalse_whenFreeTail() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertFalse(bookingRepository.hasOverlap(desk.getId(), at(12), at(13)));
    }

    @Test
    void hasOverlap_returnsFalse_whenTailCloseFree() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertFalse(bookingRepository.hasOverlap(desk.getId(), at(13), at(14)));
    }

    @Test
    void hasOverlap_returnsFalse_whenTailFree() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertFalse(bookingRepository.hasOverlap(desk.getId(), at(13), at(14)));
    }

    @Test
    void hasOverlap_returnsFalse_whenBookOtherDesk() {
        Desk desk1 = deskRepository.save(new Desk("A1"));
        Desk desk2 = deskRepository.save(new Desk("A2"));
        bookingRepository.save(new Booking(desk1, "alice", at(10), at(13)));

        assertFalse(bookingRepository.hasOverlap(desk2.getId(), at(11), at(12)));
    }

    @Test
    void save_throws_whenBookingsOverlapOnSameDesk() {
        Desk desk = deskRepository.save(new Desk("A1"));
        bookingRepository.save(new Booking(desk, "alice", at(10), at(12)));

        assertThrows(DataIntegrityViolationException.class, () ->
                bookingRepository.saveAndFlush(new Booking(desk, "bob", at(11), at(13))));
    }

    private static Instant at(int hour) {
        return Instant.parse("2026-12-10T%02d:00:00Z".formatted(hour));
    }
}
