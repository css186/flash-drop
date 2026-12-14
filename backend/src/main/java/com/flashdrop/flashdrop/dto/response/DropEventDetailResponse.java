package com.flashdrop.flashdrop.dto.response;

import com.flashdrop.flashdrop.dao.domain.DropCommodity;
import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DropEventDetailResponse {

    private Long id;

    private String name;

    private Long commodityId;

    private String description;

    private BigDecimal originalPrice;

    private BigDecimal dropPrice;

    private Integer status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer totalStock;

    private Integer availableStock;

    private List<ImageItem> images;

    public static DropEventDetailResponse from(
            DropEvent event,
            DropCommodity commodity,
            List<DropCommodityImage> commodityImages
    ) {
        DropEventDetailResponse response = new DropEventDetailResponse();
        response.setId(event.getId());
        response.setName(event.getName());
        response.setCommodityId(event.getCommodityId());
        response.setDescription(commodity.getDescription());
        response.setOriginalPrice(event.getOriginalPrice());
        response.setDropPrice(event.getDropPrice());
        response.setStatus(event.getStatus());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setTotalStock(event.getTotalStock());
        response.setAvailableStock(event.getAvailableStock());

        List<ImageItem> images = new ArrayList<>();
        if (commodityImages != null) {
            for (DropCommodityImage commodityImage : commodityImages) {
                images.add(ImageItem.from(commodityImage));
            }
        }
        response.setImages(images);

        return response;
    }
}
