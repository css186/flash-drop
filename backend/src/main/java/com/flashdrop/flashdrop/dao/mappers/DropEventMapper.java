package com.flashdrop.flashdrop.dao.mappers;

import com.flashdrop.flashdrop.dao.domain.DropEvent;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DropEventMapper {
    int insertSelective(DropEvent row);

    DropEvent selectEventById(Long id);

    List<DropEvent> selectAll();

    Integer lockStock(@Param("quantity") Integer quantity, @Param("eventId") Long eventId);

    Integer releaseStock(@Param("quantity") Integer quantity, @Param("eventId") Long eventId);
}