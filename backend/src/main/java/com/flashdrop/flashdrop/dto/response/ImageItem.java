package com.flashdrop.flashdrop.dto.response;

import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;
import lombok.Data;

@Data
public class ImageItem {

    private Long id;

    private String imageUrl;

    private Boolean isCover;

    private Integer sortOrder;

    public static ImageItem from(DropCommodityImage image) {
        ImageItem item = new ImageItem();
        item.setId(image.getId());
        item.setImageUrl(image.getImageUrl());
        item.setIsCover(image.getIsCover());
        item.setSortOrder(image.getSortOrder());
        return item;
    }

}
