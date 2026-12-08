package com.doza.deskbooking.controller.dto;

import com.doza.deskbooking.domain.Booking;

import java.time.Instant;

public record BookingResponse(
        Long id,
        Long deskId,
        String userName,
        Instant start,
        Instant end
) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getDesk().getId(),
                booking.getUserName(),
                booking.getStartTime(),
                booking.getEndTime());
    }
}