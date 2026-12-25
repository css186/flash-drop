package com.flashdrop.flashdrop.mq;

import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.message.MessageBuilder;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.producer.SendReceipt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Service
public class RocketMQUtils {

    private static final Logger logger = LoggerFactory.getLogger(RocketMQUtils.class);

    private final Producer rocketMQProducer;

    public RocketMQUtils(Producer rocketMQProducer) {
        this.rocketMQProducer = rocketMQProducer;
    }

    private final ClientServiceProvider provider = ClientServiceProvider.loadService();


    // Overload method
    public void sendMessage(String topic, String key, byte[] body) throws ClientException {
        sendMessage(topic, key, body, null);
    }


    /**
     * Send message via RocketMQ
     * @param topic Message topic
     * @param key Key(s) of the message
     * @param body Message in byte array
     * @param deliveryTime Delay message for how long (in millis, type Instant)
     * @throws ClientException ClientException
     */
    public void sendMessage(
            String topic,
            String key,
            byte[] body,
            Instant deliveryTime
    ) throws ClientException {
        MessageBuilder messageBuilder = provider.newMessageBuilder()
                // Set topic for the current message.
                .setTopic(topic)
                .setBody(body);

        // Key(s) of the message, another way to mark message besides message id.
        if (StringUtils.hasText(key)) {
            messageBuilder.setKeys(key);
        }

        if (deliveryTime != null) {
            messageBuilder.setDeliveryTimestamp(deliveryTime.toEpochMilli());
        }
        Message message = messageBuilder.build();
        SendReceipt receipt = rocketMQProducer.send(message);
        logger.info("Send message successfully, topic={}, key={}, messageId={}, deliveryTime={}",
                topic, key, receipt.getMessageId(), deliveryTime);
    }
}
