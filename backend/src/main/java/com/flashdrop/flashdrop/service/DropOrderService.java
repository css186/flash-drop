package com.flashdrop.flashdrop.service;

import com.alibaba.fastjson2.JSON;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.dto.response.DropOrderResponse;
import com.flashdrop.flashdrop.exception.ResourceNotFoundException;
import com.flashdrop.flashdrop.mq.MQConstants;
import com.flashdrop.flashdrop.mq.RocketMQUtils;
import com.flashdrop.flashdrop.utils.RedisService;
import com.flashdrop.flashdrop.utils.Snowflake;
import org.apache.rocketmq.client.apis.ClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class DropOrderService {

    private Logger logger = LoggerFactory.getLogger(DropOrderService.class);

    private final Snowflake snowflake;

    private final DropEventMapper dropEventMapper;

    private final RocketMQUtils rocketMQUtils;

    public DropOrderService(
            Snowflake snowflake,
            DropEventMapper dropEventMapper,
            RocketMQUtils rocketMQUtils
    ) {
        this.snowflake = snowflake;
        this.dropEventMapper = dropEventMapper;
        this.rocketMQUtils = rocketMQUtils;
    }

    @Autowired
    private RedisService redisService;


    public DropOrderResponse createOrder(Long eventId, Long userId, Integer quantity) {
        DropEvent event = dropEventMapper.selectEventById(eventId);
        // Valid event checks
        if (event == null) {
            throw new ResourceNotFoundException(String.format("Drop event not found (id = %d).", eventId));
        }
        // event status (0: Inactive, 1: Active)
        if (!Integer.valueOf(1).equals(event.getStatus())) {
            throw new IllegalArgumentException(String.format("Drop event is not active (id = %d).", eventId));
        }
        // event's date
        Instant now = Instant.now();
        if (now.isBefore(event.getStartTime())) {
            throw new IllegalArgumentException(String.format("Drop event has not started (id = %d).", eventId));
        }
        if (now.isAfter(event.getEndTime())) {
            throw new IllegalArgumentException(String.format("Drop event has ended (id = %d).", eventId));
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
        order.setCreatedAt(now);
        order.setExpireAt(now.plusSeconds(600));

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
