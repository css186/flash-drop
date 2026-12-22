package com.flashdrop.flashdrop.controller;

import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dto.request.CreateOrderRequest;
import com.flashdrop.flashdrop.dto.response.DropOrderResponse;
import com.flashdrop.flashdrop.service.DropOrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/orders")
public class DropOrderController {

    @Autowired
    DropOrderService dropOrderService;

    @PostMapping()
    public ResponseEntity<DropOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        DropOrderResponse response = dropOrderService.createOrder(
                request.getEventId(),
                request.getUserId(),
                request.getQuantity()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
