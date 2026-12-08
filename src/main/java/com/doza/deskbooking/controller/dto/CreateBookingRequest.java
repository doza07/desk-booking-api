package com.doza.deskbooking.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateBookingRequest(
        @NotNull Long deskId,
        @NotBlank String userName,
        @NotNull Instant start,
        @NotNull Instant end
) {}