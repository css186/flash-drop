package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.mq.DropOrderConsumer;
import com.flashdrop.flashdrop.service.RocketMQService;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
public class MQTest {

    @Autowired
    private RocketMQService rocketMQService;

    @Test
    public void sendMessageTest() throws Exception {
        rocketMQService.sendMessage("drop-order-topic", "hello world " + LocalDateTime.now());
        Thread.sleep(3000);
    }

}
