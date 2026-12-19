package com.flashdrop.flashdrop.service;

import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DropEventOversellService {

    @Autowired
    private DropEventMapper dropEventMapper;

    public String oversellDemo(Long eventId) {
        DropEvent event = dropEventMapper.selectByPrimaryKey(eventId);

        Integer currentStock = event.getAvailableStock();
        String result;
        if (currentStock > 0) {
            result = "Your order is secured!";
            System.out.println(result);
            currentStock = currentStock - 1;
            event.setAvailableStock(currentStock);
            dropEventMapper.updateByPrimaryKey(event);
        }
        else {
            result = "Sorry! We are out of stock.";
            System.out.println(result);
        }
        return result;
    }
}
