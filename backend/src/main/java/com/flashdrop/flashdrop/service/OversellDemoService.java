package com.flashdrop.flashdrop.service;

import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.utils.RedisService;
import org.springframework.stereotype.Service;

@Service
public class OversellDemoService {

    private final DropEventMapper dropEventMapper;

    private final RedisService redisService;

    public OversellDemoService(
            DropEventMapper dropEventMapper,
            RedisService redisService
    ) {
        this.dropEventMapper = dropEventMapper;
        this.redisService = redisService;
    }

    // public String oversellDemo(Long eventId) {
    //     DropEvent event = dropEventMapper.selectByPrimaryKey(eventId);
    //
    //     Integer currentStock = event.getAvailableStock();
    //     String result;
    //     if (currentStock > 0) {
    //         result = "Your order is secured!";
    //         System.out.println(result);
    //         currentStock = currentStock - 1;
    //         event.setAvailableStock(currentStock);
    //         dropEventMapper.updateByPrimaryKey(event);
    //     }
    //     else {
    //         result = "Sorry! We are out of stock.";
    //         System.out.println(result);
    //     }
    //     return result;
    // }

    public String oversellDemo(Long eventId) {
        String key = "stock:" + eventId;
        boolean result = redisService.stockDeductionValidator(key);
        return result ? "Your order is secured!" : "Sorry! We are out of stock.";
    }
}
