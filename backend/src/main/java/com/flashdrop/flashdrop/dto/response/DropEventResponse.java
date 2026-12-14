package com.flashdrop.flashdrop.dto.response;

import com.flashdrop.flashdrop.dao.domain.DropEvent;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DropEventResponse {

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


    public static DropEventResponse from(DropEvent event) {
        DropEventResponse response = new DropEventResponse();
        response.setId(event.getId());
        response.setName(event.getName());
        response.setCommodityId(event.getCommodityId());
        response.setOriginalPrice(event.getOriginalPrice());
        response.setDropPrice(event.getDropPrice());
        response.setStatus(event.getStatus());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setTotalStock(event.getTotalStock());
        response.setAvailableStock(event.getAvailableStock());
        response.setLockedStock(event.getLockedStock());
        return response;
    }

}
