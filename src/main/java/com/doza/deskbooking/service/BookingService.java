package com.doza.deskbooking.service;

import com.doza.deskbooking.domain.Booking;
import com.doza.deskbooking.domain.Desk;
import com.doza.deskbooking.exception.BookingConflictException;
import com.doza.deskbooking.exception.DeskNotFoundException;
import com.doza.deskbooking.repository.BookingRepository;
import com.doza.deskbooking.repository.DeskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final DeskRepository deskRepository;

    @Autowired
    public BookingService(BookingRepository bookingRepository, DeskRepository deskRepository) {
        this.bookingRepository = bookingRepository;
        this.deskRepository = deskRepository;
    }

    @Transactional
    public Booking create(Long deskId, String userName, Instant start, Instant end) {
        Desk desk = deskRepository.findByIdForUpdate(deskId).orElseThrow(
                () -> new DeskNotFoundException(deskId)
        );

        if (bookingRepository.hasOverlap(deskId, start, end)) {
            throw new BookingConflictException();
        }

        return bookingRepository.save(new Booking(
                desk, userName, start, end
        ));
    }

    public List<Booking> findByDesk(Long deskId) {
        if (!deskRepository.existsById(deskId)) {
            throw new DeskNotFoundException(deskId);
        }
        return bookingRepository.findByDeskIdOrderByStartTimeAsc(deskId);
    }
}
