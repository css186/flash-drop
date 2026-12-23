package com.flashdrop.flashdrop.mq;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.exception.InsufficientStockException;
import com.flashdrop.flashdrop.service.DropOrderService;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.MessageListener;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class DropOrderConsumer implements MessageListener {

    private static final Logger logger = LoggerFactory.getLogger(DropOrderConsumer.class);

    private final DropOrderService dropOrderService;

    public DropOrderConsumer(
            DropOrderService dropOrderService
    ) {
        this.dropOrderService = dropOrderService;
    }


    @Override
    public ConsumeResult consume(MessageView messageView) {
        String body = null;
        DropOrder order = null;
        // Consume order and insert into DB
        try {
            body = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
            // Convert into POJO
            order = JSON.parseObject(body, DropOrder.class);

            if (order == null) {
                logger.error(
                        "Invalid order message, messageId={}, body={}",
                        messageView.getMessageId(),
                        body
                );
                return ConsumeResult.SUCCESS;
            }

            // Consume order and do update to DB (order and lock stock)
            dropOrderService.insertOrderAndLockStock(order);

            logger.info("Order inserted into DB, orderNo={}", order.getOrderNo());
            return ConsumeResult.SUCCESS;
        }
        catch (DuplicateKeyException e) {
            logger.warn("Duplicate order ignored, messageId={}", messageView.getMessageId());
            return ConsumeResult.SUCCESS;
        }
        catch (JSONException | DataIntegrityViolationException e) {
            logger.error(
                    "Invalid order: message dropped, messageId={}, body={}",
                    messageView.getMessageId(),
                    body,
                    e
            );
            return ConsumeResult.SUCCESS;
        }

        // If out of stock
        catch (InsufficientStockException e) {
            logger.warn(
                    "Invalid order: insufficient stock, messageId={}, orderNo={}, eventId={}",
                    messageView.getMessageId(),
                    order != null ? order.getOrderNo() : null,
                    order != null ? order.getDropEventId() : null
            );
            return ConsumeResult.SUCCESS;
        }

        // Only system errors can be retried
        catch (Exception e) {
            logger.error("Failed to consume order, messageId={}", messageView.getMessageId(), e);
            return ConsumeResult.FAILURE;
        }
    }
}
