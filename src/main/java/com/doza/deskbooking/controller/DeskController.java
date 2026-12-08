package com.doza.deskbooking.controller;

import com.doza.deskbooking.controller.dto.CreateDeskRequest;
import com.doza.deskbooking.controller.dto.DeskResponse;
import com.doza.deskbooking.domain.Desk;
import com.doza.deskbooking.service.DeskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/desks")
public class DeskController {

    private final DeskService deskService;

    @Autowired
    public DeskController(DeskService deskService) {
        this.deskService = deskService;
    }

    @GetMapping
    public List<DeskResponse> getAllDesk() {
        return deskService.findAll()
                .stream().map(DeskResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeskResponse create(@Valid @RequestBody CreateDeskRequest request) {
        Desk desk = deskService.create(request.name());

        return DeskResponse.from(desk);
    }
}
