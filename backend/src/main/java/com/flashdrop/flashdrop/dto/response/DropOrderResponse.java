package com.flashdrop.flashdrop.dto.response;

import com.flashdrop.flashdrop.dao.domain.DropOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DropOrderResponse {

    private String orderNo;

    private Integer orderStatus;

    private Long dropEventId;

    private Long userId;

    private BigDecimal orderAmount;

    private LocalDateTime createdAt;

    private LocalDateTime expireAt;

    private LocalDateTime paidAt;

    public static DropOrderResponse from(DropOrder order) {
        DropOrderResponse response = new DropOrderResponse();
        response.setOrderNo(order.getOrderNo());
        response.setOrderStatus(order.getOrderStatus());
        response.setDropEventId(order.getDropEventId());
        response.setUserId(order.getUserId());
        response.setOrderAmount(order.getOrderAmount());
        response.setCreatedAt(order.getCreatedAt());
        response.setExpireAt(order.getCreatedAt());
        response.setPaidAt(order.getPaidAt());
        return response;
    }

}
