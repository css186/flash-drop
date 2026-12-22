package com.flashdrop.flashdrop.dao.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class DropOrder {

    private Long id;

    private String orderNo;

    private Integer orderStatus;

    private Long dropEventId;

    private Long userId;

    private Integer quantity;

    private BigDecimal orderAmount;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant expireAt;

    private Instant paidAt;

}
