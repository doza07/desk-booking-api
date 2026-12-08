package com.doza.deskbooking.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDeskRequest(
        @NotBlank @Size(max = 255) String name
) {
}
