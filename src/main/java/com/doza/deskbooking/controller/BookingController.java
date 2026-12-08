package com.doza.deskbooking.controller;

import com.doza.deskbooking.service.BookingService;
import com.doza.deskbooking.controller.dto.BookingResponse;
import com.doza.deskbooking.controller.dto.CreateBookingRequest;
import com.doza.deskbooking.domain.Booking;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingResponse> list(@RequestParam Long deskId) {
        return bookingService.findByDesk(deskId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest request) {
        Booking booking = bookingService.create(
                request.deskId(),
                request.userName(),
                request.start(),
                request.end());

        return BookingResponse.from(booking);
    }
}