package com.flashdrop.flashdrop.controller;

import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dto.request.CreateOrderRequest;
import com.flashdrop.flashdrop.dto.response.DropOrderResponse;
import com.flashdrop.flashdrop.service.DropOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/orders")
public class DropOrderController {

    private final DropOrderService dropOrderService;

    public DropOrderController(DropOrderService dropOrderService) {
        this.dropOrderService = dropOrderService;
    }

    @PostMapping()
    public ResponseEntity<DropOrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        DropOrderResponse response = dropOrderService.createOrder(
                request.getEventId(),
                request.getUserId(),
                request.getQuantity()
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{orderNo}")
    public ResponseEntity<DropOrderResponse> getOrderByOrderNo(@PathVariable String orderNo) {
        DropOrderResponse response = dropOrderService.getOrderByOrderNo(orderNo);
        return ResponseEntity.ok(response);
    }

}
