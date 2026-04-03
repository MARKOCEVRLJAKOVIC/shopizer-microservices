package com.shopizer.notification.listener;

import com.shopizer.notification.config.RabbitMQConfig;
import com.shopizer.notification.event.*;
import com.shopizer.notification.service.EmailNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventListener {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationEventListener.class);

    private final EmailNotificationService emailService;

    public NotificationEventListener(EmailNotificationService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ORDER_PLACED)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        LOG.info("Received OrderPlacedEvent for order #{}", event.getOrderId());
        emailService.sendOrderConfirmation(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CUSTOMER_REGISTERED)
    public void handleCustomerRegistered(CustomerRegisteredEvent event) {
        LOG.info("Received CustomerRegisteredEvent for {}", event.getCustomerEmail());
        emailService.sendRegistrationWelcome(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CONTACT_SUBMITTED)
    public void handleContactSubmitted(ContactFormSubmittedEvent event) {
        LOG.info("Received ContactFormSubmittedEvent from {}", event.getContactEmail());
        emailService.sendContactNotification(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ORDER_STATUS_CHANGED)
    public void handleOrderStatusChanged(OrderStatusChangedEvent event) {
        LOG.info("Received OrderStatusChangedEvent for order #{}", event.getOrderId());
        emailService.sendOrderStatusUpdate(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_ORDER_DOWNLOAD_READY)
    public void handleOrderDownloadReady(OrderDownloadReadyEvent event) {
        LOG.info("Received OrderDownloadReadyEvent for order #{}", event.getOrderId());
        emailService.sendOrderDownloadReady(event);
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_CUSTOMER_PASSWORD_CHANGED)
    public void handleCustomerPasswordChanged(CustomerPasswordChangedEvent event) {
        LOG.info("Received CustomerPasswordChangedEvent for {}", event.getCustomerEmail());
        emailService.sendPasswordChangedNotification(event);
    }
}
