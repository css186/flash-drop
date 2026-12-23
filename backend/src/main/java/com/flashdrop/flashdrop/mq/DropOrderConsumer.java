package com.flashdrop.flashdrop.mq;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.dao.mappers.DropOrderMapper;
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


    private final DropOrderMapper dropOrderMapper;

    public DropOrderConsumer(DropOrderMapper dropOrderMapper) {
        this.dropOrderMapper = dropOrderMapper;
    }


    @Override
    public ConsumeResult consume(MessageView messageView) {
        String body = null;

        // Consume order and insert into DB
        try {
            body = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
            // Convert into POJO
            DropOrder order = JSON.parseObject(body, DropOrder.class);

            if (order == null) {
                logger.error(
                        "Invalid order message, messageId={}, body={}",
                        messageView.getMessageId(),
                        body
                );
                return ConsumeResult.SUCCESS;
            }

            dropOrderMapper.insertOrder(order);
            logger.info("Order inserted into DB, orderNo={}", order.getOrderNo());
            return ConsumeResult.SUCCESS;
        }
        catch (DuplicateKeyException e) {
            logger.warn("Duplicate order ignored, messageId={}", messageView.getMessageId());
            return ConsumeResult.SUCCESS;
        }
        catch (JSONException | DataIntegrityViolationException e) {
            logger.error(
                    "Invalid order, message dropped, messageId={}, body={}",
                    messageView.getMessageId(),
                    body,
                    e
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
