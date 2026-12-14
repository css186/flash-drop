package com.flashdrop.flashdrop.service;

import com.flashdrop.flashdrop.dao.domain.DropCommodityImage;
import com.flashdrop.flashdrop.dao.mappers.DropCommodityImageMapper;
import com.flashdrop.flashdrop.dao.mappers.DropCommodityMapper;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.dao.domain.DropCommodity;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dto.request.DropEventRequest;
import com.flashdrop.flashdrop.dto.response.DropEventDetailResponse;
import com.flashdrop.flashdrop.dto.response.DropEventResponse;
import com.flashdrop.flashdrop.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DropEventService {

    @Autowired
    DropCommodityMapper dropCommodityMapper;

    @Autowired
    DropEventMapper dropEventMapper;

    @Autowired
    DropCommodityImageMapper dropCommodityImageMapper;

    public DropEventResponse addDropEvent(DropEventRequest request) {
        // Check datetime
        LocalDateTime startTime = request.getStartTime();
        LocalDateTime endTime = request.getEndTime();
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Invalid event time");
        }

        // Check commodity exists
        Long id = request.getCommodityId();
        DropCommodity dropCommodity = dropCommodityMapper.selectByPrimaryKey(id);
        if (dropCommodity == null) {
            throw new IllegalArgumentException("Commodity does not exist.");
        }

        DropEvent newEvent = new DropEvent();
        newEvent.setName(request.getName());
        newEvent.setCommodityId(request.getCommodityId());
        newEvent.setOriginalPrice(request.getOriginalPrice());
        newEvent.setDropPrice(request.getDropPrice());
        newEvent.setStatus(request.getStatus());
        newEvent.setStartTime(request.getStartTime());
        newEvent.setEndTime(request.getEndTime());
        newEvent.setTotalStock(request.getTotalStock());

        newEvent.setAvailableStock(request.getTotalStock());
        newEvent.setLockedStock(0);

        // Insert into DB
        dropEventMapper.insertSelective(newEvent);

        // Return response
        return DropEventResponse.from(newEvent);

    }

    public List<DropEventResponse> getDropEvents() {
        return dropEventMapper.selectAll().stream().map(DropEventResponse::from).toList();
    }

    public DropEventDetailResponse getDropEventDetail(Long id) {
        // 1. Query event using PK
        DropEvent event = dropEventMapper.selectByPrimaryKey(id);

        // null check
        if (event == null) {
            throw new ResourceNotFoundException("Drop event not found (id = " + id + ").");
        }

        // 2. Query commodity using commodity ID
        DropCommodity commodity = dropCommodityMapper.selectByPrimaryKey(event.getCommodityId());

        // null check
        if (commodity == null) {
            throw new ResourceNotFoundException("Commodity not found (id = " + event.getCommodityId() + ").");
        }

        // 3. Query commodity using idx_commodity_sort
        List<DropCommodityImage> images = dropCommodityImageMapper.selectByCommodityId(event.getCommodityId());

        // 4. Return the response
        return DropEventDetailResponse.from(event, commodity, images);

    }
}
