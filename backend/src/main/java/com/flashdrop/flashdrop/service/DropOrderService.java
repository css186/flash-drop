package com.flashdrop.flashdrop.service;

import com.alibaba.fastjson2.JSON;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.dto.response.DropOrderResponse;
import com.flashdrop.flashdrop.exception.ResourceNotFoundException;
import com.flashdrop.flashdrop.mq.MQConstants;
import com.flashdrop.flashdrop.mq.RocketMQUtils;
import com.flashdrop.flashdrop.utils.Snowflake;
import org.apache.rocketmq.client.apis.ClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class DropOrderService {

    private Logger logger = LoggerFactory.getLogger(DropOrderService.class);

    @Autowired
    private Snowflake snowflake;

    @Autowired
    private DropEventMapper dropEventMapper;

    @Autowired
    private RocketMQUtils rocketMQUtils;


    public DropOrderResponse createOrder(Long eventId, Long userId, Integer quantity) {
        DropEvent event = dropEventMapper.selectEventById(eventId);
        if (event == null) {
            throw new ResourceNotFoundException("Drop event not found (id = " + eventId + ").");
        }

        DropOrder order = new DropOrder();

        // Use snowflake algorithm to create orderId
        String orderNumStr = String.valueOf(snowflake.nextId());
        order.setOrderNo(orderNumStr);
        // 0 -> pending
        order.setOrderStatus(0);
        order.setDropEventId(event.getId());
        order.setUserId(userId);
        order.setQuantity(quantity);
        // Calculate total order amount
        BigDecimal totalAmount = event.getDropPrice().multiply(BigDecimal.valueOf(quantity));
        order.setOrderAmount(totalAmount);
        order.setCreatedAt(LocalDateTime.now());
        order.setExpireAt(order.getCreatedAt().plusMinutes(10));

        // Send order info into MQ
        try {
            rocketMQUtils.sendMessage(
                    MQConstants.TOPIC_ORDER,
                    // Use order no. as key
                    orderNumStr,
                    JSON.toJSONBytes(order)
            );
        }
        catch (ClientException e) {
            logger.error("MQ send message failed, orderNo={}", orderNumStr, e);
            throw new RuntimeException(e);
        }

        return DropOrderResponse.from(order);

    }
}
