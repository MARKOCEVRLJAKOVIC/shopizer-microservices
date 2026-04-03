package com.shopizer.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "shopizer.notifications";

    public static final String QUEUE_ORDER_PLACED              = "notification.order.placed";
    public static final String QUEUE_CUSTOMER_REGISTERED       = "notification.customer.registered";
    public static final String QUEUE_CONTACT_SUBMITTED         = "notification.contact.submitted";
    public static final String QUEUE_ORDER_STATUS_CHANGED      = "notification.order.status.changed";
    public static final String QUEUE_ORDER_DOWNLOAD_READY      = "notification.order.download.ready";
    public static final String QUEUE_CUSTOMER_PASSWORD_CHANGED = "notification.customer.password.changed";

    // Routing keys (same as queue names for clarity)
    public static final String RK_ORDER_PLACED              = QUEUE_ORDER_PLACED;
    public static final String RK_CUSTOMER_REGISTERED       = QUEUE_CUSTOMER_REGISTERED;
    public static final String RK_CONTACT_SUBMITTED         = QUEUE_CONTACT_SUBMITTED;
    public static final String RK_ORDER_STATUS_CHANGED      = QUEUE_ORDER_STATUS_CHANGED;
    public static final String RK_ORDER_DOWNLOAD_READY      = QUEUE_ORDER_DOWNLOAD_READY;
    public static final String RK_CUSTOMER_PASSWORD_CHANGED = QUEUE_CUSTOMER_PASSWORD_CHANGED;

    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean public Queue orderPlacedQueue()            { return new Queue(QUEUE_ORDER_PLACED, true); }
    @Bean public Queue customerRegisteredQueue()     { return new Queue(QUEUE_CUSTOMER_REGISTERED, true); }
    @Bean public Queue contactSubmittedQueue()       { return new Queue(QUEUE_CONTACT_SUBMITTED, true); }
    @Bean public Queue orderStatusChangedQueue()     { return new Queue(QUEUE_ORDER_STATUS_CHANGED, true); }
    @Bean public Queue orderDownloadReadyQueue()     { return new Queue(QUEUE_ORDER_DOWNLOAD_READY, true); }
    @Bean public Queue customerPasswordChangedQueue(){ return new Queue(QUEUE_CUSTOMER_PASSWORD_CHANGED, true); }

    @Bean public Binding bindOrderPlaced(Queue orderPlacedQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(orderPlacedQueue).to(notificationExchange).with(RK_ORDER_PLACED);
    }
    @Bean public Binding bindCustomerRegistered(Queue customerRegisteredQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(customerRegisteredQueue).to(notificationExchange).with(RK_CUSTOMER_REGISTERED);
    }
    @Bean public Binding bindContactSubmitted(Queue contactSubmittedQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(contactSubmittedQueue).to(notificationExchange).with(RK_CONTACT_SUBMITTED);
    }
    @Bean public Binding bindOrderStatusChanged(Queue orderStatusChangedQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(orderStatusChangedQueue).to(notificationExchange).with(RK_ORDER_STATUS_CHANGED);
    }
    @Bean public Binding bindOrderDownloadReady(Queue orderDownloadReadyQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(orderDownloadReadyQueue).to(notificationExchange).with(RK_ORDER_DOWNLOAD_READY);
    }
    @Bean public Binding bindCustomerPasswordChanged(Queue customerPasswordChangedQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(customerPasswordChangedQueue).to(notificationExchange).with(RK_CUSTOMER_PASSWORD_CHANGED);
    }

    @Bean
    public MessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter jackson2JsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2JsonMessageConverter);
        return template;
    }
}
