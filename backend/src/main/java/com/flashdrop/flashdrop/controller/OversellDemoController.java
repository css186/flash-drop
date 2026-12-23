package com.flashdrop.flashdrop.controller;


import com.flashdrop.flashdrop.service.OversellDemoService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/events")
public class OversellDemoController {

    private final OversellDemoService oversellDemoService;

    public OversellDemoController(OversellDemoService oversellDemoService) {
        this.oversellDemoService = oversellDemoService;
    }

    @PostMapping("/{eventId}")
    public String oversellDemo(@PathVariable Long eventId) {
        String result = oversellDemoService.oversellDemo(eventId);
        System.out.println(result);
        return result;
    }


}
