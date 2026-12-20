package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropCommodity;

public interface DropCommodityMapper {
    DropCommodity selectByPrimaryKey(Long id);
}