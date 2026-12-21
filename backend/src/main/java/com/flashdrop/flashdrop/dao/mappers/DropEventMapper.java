package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropEvent;

import java.util.List;

public interface DropEventMapper {
    int insertSelective(DropEvent row);

    DropEvent selectEventById(Long id);

    List<DropEvent> selectAll();
}