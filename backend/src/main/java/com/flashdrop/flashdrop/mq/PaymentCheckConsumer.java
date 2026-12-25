package com.flashdrop.flashdrop.mq;

import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.service.DropOrderService;
import com.flashdrop.flashdrop.utils.RedisService;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.MessageListener;
import org.apache.rocketmq.client.apis.message.MessageView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class PaymentCheckConsumer implements MessageListener {

    private static final Logger logger = LoggerFactory.getLogger(PaymentCheckConsumer.class);

    private final DropOrderService dropOrderService;

    private final RedisService redisService;

    public PaymentCheckConsumer(
            DropOrderService dropOrderService,
            RedisService redisService
    ) {
        this.dropOrderService = dropOrderService;
        this.redisService = redisService;
    }


    @Override
    public ConsumeResult consume(MessageView messageView) {
        String orderNo = null;

        try {
            orderNo = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
            // Check close result
            DropOrderService.CloseOrderResult result = dropOrderService.closeExpiredOrder(orderNo);

            if (result == null) {
                logger.warn("Order not found for payment check, retrying, messageId={}, orderNo={}",
                        messageView.getMessageId(), orderNo);
                return ConsumeResult.FAILURE;
            }

            if (result.successful()) {
                DropOrder closedOrder = result.order();
                String eventKey = "stock:" + closedOrder.getDropEventId();
                try {
                    boolean restored = redisService.restoreStock(eventKey, closedOrder.getQuantity());
                    if (!restored) {
                        logger.error(
                                "Failed to restore Redis stock after closing order, key={}, quantity={}, orderNo={}",
                                eventKey,
                                closedOrder.getQuantity(),
                                orderNo
                        );
                    }
                }
                catch (Exception e) {
                    logger.error(
                            "Error restoring Redis stock after closing order, key={}, quantity={}, orderNo={}",
                            eventKey,
                            closedOrder.getQuantity(),
                            orderNo,
                            e
                    );
                }
            }
            return ConsumeResult.SUCCESS;
        }
        catch (Exception e) {
            logger.error("Failed to consume order, messageId={}, orderId={}",
                    messageView.getMessageId(),
                    orderNo,
                    e
            );
            return ConsumeResult.FAILURE;
        }
    }
}
