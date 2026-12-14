package com.flashdrop.flashdrop.db.mappers;

import com.flashdrop.flashdrop.db.po.DropEvent;

public interface DropEventMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DropEvent row);

    int insertSelective(DropEvent row);

    DropEvent selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DropEvent row);

    int updateByPrimaryKey(DropEvent row);
}