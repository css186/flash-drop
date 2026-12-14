package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropCommodity;

public interface DropCommodityMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DropCommodity row);

    int insertSelective(DropCommodity row);

    DropCommodity selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DropCommodity row);

    int updateByPrimaryKeyWithBLOBs(DropCommodity row);

    int updateByPrimaryKey(DropCommodity row);
}