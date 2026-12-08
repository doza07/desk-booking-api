package com.doza.deskbooking.exception;

public class DeskNotFoundException extends RuntimeException {
    public DeskNotFoundException(Long deskId) {
        super("Desk not found: " + deskId);
    }
}
