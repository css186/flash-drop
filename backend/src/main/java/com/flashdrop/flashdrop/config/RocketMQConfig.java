package com.flashdrop.flashdrop.config;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientConfigurationBuilder;
import org.apache.rocketmq.client.apis.ClientException;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.FilterExpressionType;
import org.apache.rocketmq.client.apis.consumer.MessageListener;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class RocketMQConfig {

    @Value("${rocketmq.name-server}")
    private String endpoint;

    /**
     * Base MQ Producer
     * @return MQ producer
     * @throws ClientException
     */
    @Bean(destroyMethod = "close")
    public Producer rocketMQProducer() throws ClientException {
        ClientServiceProvider provider = ClientServiceProvider.loadService();
        ClientConfigurationBuilder builder = ClientConfiguration.newBuilder().setEndpoints(endpoint);
        ClientConfiguration configuration = builder.build();
        // When initializing Producer, communication configuration and pre-bound Topic need to be set.
        Producer producer = provider.newProducerBuilder()
                .setClientConfiguration(configuration)
                .build();

        return producer;
    }

    /**
     * Base MQ Consumer
     *
     * @param consumerGroup   consumer group
     * @param topic           topic to consume
     * @param messageListener message listener
     * @return MQ Consumer
     * @throws ClientException
     */
    public PushConsumer rocketMQConsumer(
            String consumerGroup,
            String topic,
            MessageListener messageListener
    ) throws ClientException {
        ClientServiceProvider provider = ClientServiceProvider.loadService();
        ClientConfiguration clientConfiguration = ClientConfiguration.newBuilder()
                .setEndpoints(endpoint)
                .build();
        // Subscription message filtering rule, indicating subscription to all Tag messages.
        String tag = "*";
        FilterExpression filterExpression = new FilterExpression(tag, FilterExpressionType.TAG);

        // Initialize PushConsumer
        PushConsumer pushConsumer = provider.newPushConsumerBuilder()
                .setClientConfiguration(clientConfiguration)
                // Set the consumer group
                .setConsumerGroup(consumerGroup)
                // Set pre-bound subscription relationship
                .setSubscriptionExpressions(Collections.singletonMap(topic, filterExpression))
                // Set the message listener
                .setMessageListener(messageListener)
                .build();
        return pushConsumer;
    }
}
