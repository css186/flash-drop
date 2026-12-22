package com.flashdrop.flashdrop.dao.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class DropCommodity {
    private Long id;

    private String name;

    private BigDecimal price;

    private Instant createdAt;

    private Instant updatedAt;

    private String description;

}