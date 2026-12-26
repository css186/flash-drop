package com.flashdrop.flashdrop;

import com.flashdrop.flashdrop.mq.MQConstants;
import com.flashdrop.flashdrop.mq.RocketMQUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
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

    // @Test
    // public void duplicatePaymentCheckTest() throws Exception {
    //     String orderNo = "130026996070612992";
    //     byte[] body = orderNo.getBytes(StandardCharsets.UTF_8);
    //
    //     rocketMQUtils.sendMessage(
    //             MQConstants.TOPIC_PAYMENT_CHECK,
    //             orderNo,
    //             body,
    //             Instant.now().plusSeconds(3)
    //     );
    //
    //     // Simulate duplicated message
    //     rocketMQUtils.sendMessage(
    //             MQConstants.TOPIC_PAYMENT_CHECK,
    //             orderNo,
    //             body,
    //             Instant.now().plusSeconds(6)
    //     );
    //
    //     Thread.sleep(10000);
    // }

}
