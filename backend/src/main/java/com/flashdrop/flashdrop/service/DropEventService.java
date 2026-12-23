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
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class DropEventService {

    private final DropCommodityMapper dropCommodityMapper;

    private final DropEventMapper dropEventMapper;

    private final DropCommodityImageMapper dropCommodityImageMapper;

    public DropEventService(
            DropCommodityMapper dropCommodityMapper,
            DropEventMapper dropEventMapper,
            DropCommodityImageMapper dropCommodityImageMapper
    ) {
        this.dropCommodityMapper = dropCommodityMapper;
        this.dropEventMapper = dropEventMapper;
        this.dropCommodityImageMapper = dropCommodityImageMapper;
    }

    public DropEventResponse addDropEvent(DropEventRequest request) {
        // Check datetime
        Instant startTime = request.getStartTime();
        Instant endTime = request.getEndTime();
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
        newEvent.setStartTime(startTime);
        newEvent.setEndTime(endTime);
        newEvent.setTotalStock(request.getTotalStock());

        newEvent.setAvailableStock(request.getTotalStock());
        newEvent.setLockedStock(0);

        // Insert into DB
        dropEventMapper.insertSelective(newEvent);

        // Return response
        return DropEventResponse.from(newEvent);

    }

    public List<DropEventResponse> getDropEvents() {
        // Get all drop events
        List<DropEvent> allEvents = dropEventMapper.selectAll();
        // Check null
        if (allEvents.isEmpty()) {
            return List.of();
        }

        // Build a mapping (commodity id -> cover image url)
        // Create a commodity ID set
        Set<Long> commodityIds = new HashSet<>();
        for (DropEvent event : allEvents) {
            commodityIds.add(event.getCommodityId());
        }

        Map<Long, String> commodityIdToUrl = new HashMap<>();
        List<DropCommodityImage> covers = dropCommodityImageMapper.selectCoversByCommodityIds(commodityIds);
        for (DropCommodityImage cover : covers) {
            commodityIdToUrl.putIfAbsent(cover.getCommodityId(), cover.getImageUrl());
        }
        List<DropEventResponse> responses = new ArrayList<>();
        for (DropEvent event: allEvents) {
            DropEventResponse response = DropEventResponse.from(
                    event,
                    commodityIdToUrl.get(event.getCommodityId())
            );
            responses.add(response);
        }
        return responses;
    }

    public DropEventDetailResponse getDropEventDetail(Long id) {
        // 1. Query event using PK
        DropEvent event = dropEventMapper.selectEventById(id);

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
