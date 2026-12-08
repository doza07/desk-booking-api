package com.doza.deskbooking.controller;

import com.doza.deskbooking.service.BookingService;
import com.doza.deskbooking.api.BookingResponse;
import com.doza.deskbooking.api.CreateBookingRequest;
import com.doza.deskbooking.domain.Booking;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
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