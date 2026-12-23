package com.flashdrop.flashdrop.controller;

import com.flashdrop.flashdrop.dto.request.DropEventRequest;
import com.flashdrop.flashdrop.dto.response.DropEventDetailResponse;
import com.flashdrop.flashdrop.dto.response.DropEventResponse;
import com.flashdrop.flashdrop.service.DropEventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/events")
public class DropEventController {

    private final DropEventService dropEventService;

    public DropEventController (DropEventService dropEventService) {
        this.dropEventService = dropEventService;
    }

    @PostMapping
    public ResponseEntity<DropEventResponse> addDropEvent(@Valid @RequestBody DropEventRequest request) {
        DropEventResponse response = dropEventService.addDropEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<DropEventResponse>> getDropEvents() {
        List<DropEventResponse> responses = dropEventService.getDropEvents();
        return ResponseEntity.ok(responses);
    }


    @GetMapping("/{id}")
    public ResponseEntity<DropEventDetailResponse> getDropEventDetail(@PathVariable Long id) {
        DropEventDetailResponse response = dropEventService.getDropEventDetail(id);
        return ResponseEntity.ok(response);
    }

}
