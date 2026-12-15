package com.flashdrop.flashdrop.dao.mappers;
import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;
import java.util.List;
import java.util.Set;

import org.apache.ibatis.annotations.Param;

public interface DropCommodityImageMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DropCommodityImage row);

    int insertSelective(DropCommodityImage row);

    DropCommodityImage selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DropCommodityImage row);

    int updateByPrimaryKey(DropCommodityImage row);

    List<DropCommodityImage> selectByCommodityId(Long id);

    List<DropCommodityImage> selectCoversByCommodityIds(@Param("commodityIds") Set<Long> commodityIds);
}