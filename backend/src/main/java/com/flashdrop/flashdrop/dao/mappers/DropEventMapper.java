package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropEvent;

import java.util.List;

public interface DropEventMapper {
    int deleteByPrimaryKey(Long id);

    int insert(DropEvent row);

    int insertSelective(DropEvent row);

    DropEvent selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(DropEvent row);

    int updateByPrimaryKey(DropEvent row);

    List<DropEvent> selectAll();
}