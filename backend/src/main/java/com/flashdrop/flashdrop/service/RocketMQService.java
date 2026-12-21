package com.flashdrop.flashdrop.service;

import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class RocketMQService {

    @Autowired
    private Producer rocketMQProducer;

    private final ClientServiceProvider provider = ClientServiceProvider.loadService();

    /**
     * Send message via RocketMQ
     * @param topic Topic
     * @param body Message Body
     * @throws ClientException
     */
    public void sendMessage(String topic, String body) throws ClientException {
        Message message = provider.newMessageBuilder()
                .setTopic(topic)
                .setBody(body.getBytes(StandardCharsets.UTF_8))
                .build();
        rocketMQProducer.send(message);
    }


}
