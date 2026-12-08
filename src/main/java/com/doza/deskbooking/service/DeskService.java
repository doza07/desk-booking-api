package com.doza.deskbooking.service;

import com.doza.deskbooking.domain.Desk;
import com.doza.deskbooking.repository.DeskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeskService {

    private final DeskRepository deskRepository;

    @Autowired
    public DeskService(DeskRepository deskRepository) {
        this.deskRepository = deskRepository;
    }

    public List<Desk> findAll() {
        return deskRepository.findAll();
    }

    public Desk create(String name) {
        return deskRepository.save(new Desk(name));
    }
}
