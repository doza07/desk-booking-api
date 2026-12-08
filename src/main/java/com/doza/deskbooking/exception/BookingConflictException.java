package com.doza.deskbooking.exception;

public class BookingConflictException extends RuntimeException {
    public BookingConflictException() {
        super("Time slot is already booked");
    }
}
