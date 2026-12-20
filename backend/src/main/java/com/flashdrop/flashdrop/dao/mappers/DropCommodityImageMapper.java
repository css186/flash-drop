package com.flashdrop.flashdrop.dao.mappers;
import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;
import java.util.List;
import java.util.Set;

import org.apache.ibatis.annotations.Param;

public interface DropCommodityImageMapper {
    List<DropCommodityImage> selectByCommodityId(Long id);

    List<DropCommodityImage> selectCoversByCommodityIds(@Param("commodityIds") Set<Long> commodityIds);
}