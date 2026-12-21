package com.flashdrop.flashdrop.mq;

import com.flashdrop.flashdrop.config.RocketMQConfig;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class DropOrderConsumer {

    private static Logger logger = LoggerFactory.getLogger(DropOrderConsumer.class);

    private static final String CONSUMER_GROUP = "drop-order-consumer-group";
    private static final String TOPIC = "drop-order-topic";

    @Bean(destroyMethod = "close")
    public PushConsumer dropOrderPushConsumer(RocketMQConfig config) throws ClientException {
        PushConsumer consumer = config.rocketMQConsumer(
                CONSUMER_GROUP,
                TOPIC,
                messageView -> {
                    String msg = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
                    logger.info("Message consumed: {}", msg);
                    return ConsumeResult.SUCCESS;
                }
        );
        return consumer;
    }
}
