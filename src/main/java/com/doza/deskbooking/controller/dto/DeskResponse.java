package com.doza.deskbooking.controller.dto;

import com.doza.deskbooking.domain.Desk;

public record DeskResponse(
        Long id,
        String name
) {

    public static DeskResponse from(Desk desk) {
        return new DeskResponse(
                desk.getId(),
                desk.getName());
    }
}
