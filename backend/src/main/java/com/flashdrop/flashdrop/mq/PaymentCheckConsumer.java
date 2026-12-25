package com.flashdrop.flashdrop.mq;

import com.flashdrop.flashdrop.dao.domain.DropOrder;
import com.flashdrop.flashdrop.service.DropOrderService;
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

    public PaymentCheckConsumer(
            DropOrderService dropOrderService
    ) {
        this.dropOrderService = dropOrderService;
    }


    @Override
    public ConsumeResult consume(MessageView messageView) {
        String orderNoStr = null;

        try {
            orderNoStr = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
            // Query DB using orderNo

        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return null;
    }
}
