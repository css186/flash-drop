package com.flashdrop.flashdrop.dao.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DropEvent {
    private Long id;

    private String name;

    private Long commodityId;

    private BigDecimal originalPrice;

    private BigDecimal dropPrice;

    private Integer status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer totalStock;

    private Integer availableStock;

    private Integer lockedStock;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}