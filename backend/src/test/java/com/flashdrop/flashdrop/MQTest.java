package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.mq.RocketMQUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@SpringBootTest
public class MQTest {

    @Autowired
    private RocketMQUtils rocketMQUtils;

    @Test
    public void sendMessageTest() throws Exception {
        String message = "hello world " + LocalDateTime.now();
        rocketMQUtils.sendMessage(
                "drop-order-topic",
                "test",
                message.getBytes(StandardCharsets.UTF_8)
        );
        Thread.sleep(3000);
    }

}
