package com.flashdrop.flashdrop.controller;


import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.service.DropEventOversellService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
public class DropEventOversellController {

    @Autowired
    private DropEventOversellService oversellService;

    @PostMapping("/{eventId}")
    public String oversellDemo(@PathVariable Long eventId) {
        return oversellService.oversellDemo(eventId);
    }


}
