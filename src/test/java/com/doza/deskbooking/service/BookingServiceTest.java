package com.doza.deskbooking.service;

import com.doza.deskbooking.domain.Booking;
import com.doza.deskbooking.domain.Desk;
import com.doza.deskbooking.exception.BookingConflictException;
import com.doza.deskbooking.exception.DeskNotFoundException;
import com.doza.deskbooking.repository.BookingRepository;
import com.doza.deskbooking.repository.DeskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private DeskRepository deskRepository;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void create_throws_whenDeskNotFound() {
        when(deskRepository.findByIdForUpdate(1L)).thenReturn(Optional.empty());

        assertThrows(DeskNotFoundException.class,
                () -> bookingService.create(1L, "alice", at(10), at(12)));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void create_throws_whenTimeSlotBooked() {
        when(deskRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(new Desk("A1")));
        when(bookingRepository.hasOverlap(1L, at(10), at(12))).thenReturn(true);

        assertThrows(BookingConflictException.class,
                () -> bookingService.create(1L, "alice", at(10), at(12)));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void create_savesBooking_whenSlotFree() {
        when(deskRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(new Desk("A1")));
        when(bookingRepository.hasOverlap(1L, at(10), at(12))).thenReturn(false);
        when(bookingRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Booking result = bookingService.create(1L, "alice", at(10), at(12));

        assertNotNull(result);
        verify(bookingRepository).save(any());
    }

    private static Instant at(int hour) {
        return Instant.parse("2026-12-10T%02d:00:00Z".formatted(hour));
    }
}
