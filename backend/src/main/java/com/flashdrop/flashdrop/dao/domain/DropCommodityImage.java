package com.flashdrop.flashdrop.dao.domain;

import lombok.Data;

import java.time.Instant;

@Data
public class DropCommodityImage {
    private Long id;

    private Long commodityId;

    private String imageUrl;

    private Boolean isCover;

    private Integer sortOrder;

    private Instant createdAt;

    private Instant updatedAt;

}