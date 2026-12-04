package com.example.ordermanagement.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.rabbit.config.RetryInterceptorBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class RabbitMQConfig {
    @Bean
    DirectExchange ordersExchange(@Value("${app.messaging.rabbit.exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange(@Value("${app.messaging.rabbit.dead-letter-exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    Queue ordersQueue(
            @Value("${app.messaging.rabbit.queue}") String queue,
            @Value("${app.messaging.rabbit.dead-letter-exchange}") String dlx,
            @Value("${app.messaging.rabbit.dead-letter-routing-key}") String deadKey) {
        return QueueBuilder.durable(queue).deadLetterExchange(dlx).deadLetterRoutingKey(deadKey).build();
    }

    @Bean
    Queue deadLetterQueue(@Value("${app.messaging.rabbit.dead-letter-queue}") String queue) {
        return QueueBuilder.durable(queue).build();
    }

    @Bean
    Binding ordersBinding(Queue ordersQueue, DirectExchange ordersExchange,
                          @Value("${app.messaging.rabbit.routing-key}") String key) {
        return BindingBuilder.bind(ordersQueue).to(ordersExchange).with(key);
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange,
                              @Value("${app.messaging.rabbit.dead-letter-routing-key}") String key) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(key);
    }

    @Bean
    MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        template.setMandatory(true);
        return template;
    }

    @Bean
    SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory, MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        factory.setDefaultRequeueRejected(false);
        factory.setAdviceChain(RetryInterceptorBuilder.stateless()
                .maxAttempts(3)
                .backOffOptions(1000, 2.0, 10000)
                .recoverer(new RejectAndDontRequeueRecoverer())
                .build());
        return factory;
    }
}
