package com.flashdrop.flashdrop.config;

import com.flashdrop.flashdrop.mq.DropOrderConsumer;
import com.flashdrop.flashdrop.mq.MQConstants;
import com.flashdrop.flashdrop.mq.PaymentCheckConsumer;
import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.*;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.java.impl.Client;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class RocketMQConfig {

    private static final Logger logger = LoggerFactory.getLogger(RocketMQConfig.class);

    @Value("${rocketmq.endpoints}")
    private String endpoints;

    private final ClientServiceProvider provider = ClientServiceProvider.loadService();

    private ClientConfiguration buildClientConfig() {
        return ClientConfiguration.newBuilder().setEndpoints(endpoints).build();
    }

    /**
     * Helper function to create a push consumer for rocketMQ
     * @param consumerGroup consumer group
     * @param topic topic
     * @param listener message listener
     * @return a built push consumer
     * @throws ClientException
     */
    private PushConsumer buildPushConsumer(
            String consumerGroup,
            String topic,
            MessageListener listener
    ) throws ClientException {
        FilterExpression filterExpression = new FilterExpression(
                MQConstants.TAG_ALL,
                FilterExpressionType.TAG
        );

        return provider.newPushConsumerBuilder()
                // Set configuration
                .setClientConfiguration(buildClientConfig())
                // Set consumer group name
                .setConsumerGroup(consumerGroup)
                // Set the subscription for the consumer
                .setSubscriptionExpressions(Collections.singletonMap(
                        topic,
                        filterExpression
                ))
                // Handle the received message and return consume result.
                .setMessageListener(listener)
                .build();
    }


    @Bean(destroyMethod = "close")
    public Producer rocketMQProducer() throws ClientException {
        return provider.newProducerBuilder().setClientConfiguration(buildClientConfig()).build();
    }


    @Bean(destroyMethod = "close")
    public PushConsumer orderConsumer(DropOrderConsumer dropOrderConsumer) throws ClientException {
        return buildPushConsumer(
          MQConstants.CONSUMER_GROUP_ORDER,
          MQConstants.TOPIC_ORDER,
          dropOrderConsumer
        );
    }

    @Bean(destroyMethod = "close")
    public PushConsumer checkConsumer(PaymentCheckConsumer paymentCheckConsumer) throws ClientException {
        return buildPushConsumer(
                MQConstants.CONSUMER_GROUP_PAYMENT_CHECK,
                MQConstants.TOPIC_PAYMENT_CHECK,
                paymentCheckConsumer
        );
    }
}
