package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;

import java.util.List;

public interface DropCommodityImageMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DropCommodityImage row);

    int insertSelective(DropCommodityImage row);

    DropCommodityImage selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DropCommodityImage row);

    int updateByPrimaryKey(DropCommodityImage row);

    List<DropCommodityImage> selectByCommodityId(Long id);
}