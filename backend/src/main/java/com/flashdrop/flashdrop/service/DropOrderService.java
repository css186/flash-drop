package com.flashdrop.flashdrop.service;

import com.alibaba.fastjson2.JSON;
import com.flashdrop.flashdrop.dao.domain.DropEvent;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dao.mappers.DropEventMapper;
import com.flashdrop.flashdrop.dao.mappers.DropOrderMapper;
import com.flashdrop.flashdrop.dto.response.DropOrderResponse;
import com.flashdrop.flashdrop.exception.InsufficientStockException;
import com.flashdrop.flashdrop.exception.ResourceNotFoundException;
import com.flashdrop.flashdrop.mq.MQConstants;
import com.flashdrop.flashdrop.mq.RocketMQUtils;
import com.flashdrop.flashdrop.utils.RedisService;
import com.flashdrop.flashdrop.utils.Snowflake;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
public class DropOrderService {

    private final DropOrderMapper dropOrderMapper;
    private static final Logger logger = LoggerFactory.getLogger(DropOrderService.class);

    private final Snowflake snowflake;

    private final DropEventMapper dropEventMapper;

    private final RocketMQUtils rocketMQUtils;

    private final RedisService redisService;

    public DropOrderService(
            Snowflake snowflake,
            DropEventMapper dropEventMapper,
            RocketMQUtils rocketMQUtils,
            RedisService redisService,
            DropOrderMapper dropOrderMapper) {
        this.snowflake = snowflake;
        this.dropEventMapper = dropEventMapper;
        this.rocketMQUtils = rocketMQUtils;
        this.redisService = redisService;
        this.dropOrderMapper = dropOrderMapper;
    }

    public record CloseOrderResult(DropOrder order, boolean successful) {}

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
        // Let snowflake's exception handled by GlobalExceptionHandler
        String orderNumStr = String.valueOf(snowflake.nextId());
        order.setOrderNo(orderNumStr);
        // 0: failed; 1: pending ; 2: paid
        order.setOrderStatus(1);
        order.setDropEventId(event.getId());
        order.setUserId(userId);
        order.setQuantity(quantity);
        // Calculate total order amount
        BigDecimal totalAmount = event.getDropPrice().multiply(BigDecimal.valueOf(quantity));
        order.setOrderAmount(totalAmount);
        order.setCreatedAt(now);
        order.setExpireAt(now.plusSeconds(600));

        // Handle high concurrency using Redis + Lua
        String eventKey = "stock:" + event.getId();
        boolean isStockEnough = redisService.stockDeductionValidator(eventKey, quantity);
        if (!isStockEnough) {
            throw new InsufficientStockException("Sorry! We are out of stock.");
        }

        // Send order info into MQ
        try {
            rocketMQUtils.sendMessage(
                    MQConstants.TOPIC_ORDER,
                    // Use order no. as key
                    orderNumStr,
                    JSON.toJSONBytes(order)
            );
        }
        // Catch all exception, and restore the stock
        catch (Exception e) {
            // Restore available stock in Redis
            boolean isStockRestored = redisService.restoreStock(eventKey, quantity);
            if (!isStockRestored) {
                logger.error("Failed to restore Redis stock, key={}, quantity={}, orderNo={}",
                        eventKey, quantity, orderNumStr);
            }
            logger.error(
                    "MQ failed to send message, orderNo={}, eventId={}",
                    orderNumStr,
                    event.getId(),
                    e
            );
            throw new RuntimeException(e);
        }

        // Send delayed message for payment checks
        try {
            rocketMQUtils.sendMessage(
                    MQConstants.TOPIC_PAYMENT_CHECK,
                    orderNumStr,
                    orderNumStr.getBytes(StandardCharsets.UTF_8),
                    order.getExpireAt()
            );
        }
        catch (Exception e) {
            logger.error(
                    "MQ failed to send delayed message, orderNo={}, eventId={}, expireAt={}",
                    orderNumStr,
                    event.getId(),
                    order.getExpireAt(),
                    e
            );
        }

        return DropOrderResponse.from(order);

    }

    @Transactional(rollbackFor = Exception.class)
    public void insertOrderAndLockStock(DropOrder order) {
        // Insert into order table
        dropOrderMapper.insertOrder(order);

        // Lock stock
        Integer affectedRows = dropEventMapper.lockStock(order.getQuantity(), order.getDropEventId());
        if (affectedRows == 0) {
            throw new InsufficientStockException("Insufficient stock for eventId=" + order.getDropEventId());
        }
    }

    public DropOrderResponse getOrderByOrderNo(String orderNo) {
        DropOrder order = dropOrderMapper.getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new ResourceNotFoundException(String.format("Order not found (Order no. = %s).", orderNo));
        }
        return DropOrderResponse.from(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public CloseOrderResult closeExpiredOrder(String orderNo) {
        DropOrder order = dropOrderMapper.getOrderByOrderNo(orderNo);
        if (order == null) {
            return null;
        }
        Integer affectedRows = dropOrderMapper.closeOrderIfPending(orderNo);
        if (affectedRows == 0) {
            return new CloseOrderResult(order, false);
        }

        // Release stock
        Integer releasedRows = dropEventMapper.releaseStock(order.getQuantity(), order.getDropEventId());
        if (releasedRows == 0) {
            throw new IllegalStateException("Failed to release locked stock (orderNo=" + orderNo + ")");
        }
        order.setOrderStatus(0);
        return new CloseOrderResult(order, true);
    }
}
