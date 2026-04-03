package com.shopizer.notification.listener;

import com.shopizer.notification.event.*;
import com.shopizer.notification.service.EmailNotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

/**
 * Verify that each listener method delegates to the correct EmailNotificationService method.
 */
@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    private EmailNotificationService emailService;

    @InjectMocks
    private NotificationEventListener listener;

    @Test
    void handleOrderPlaced_delegatesToService() {
        OrderPlacedEvent event = OrderPlacedEvent.builder().orderId(1L).build();
        listener.handleOrderPlaced(event);
        verify(emailService).sendOrderConfirmation(event);
    }

    @Test
    void handleCustomerRegistered_delegatesToService() {
        CustomerRegisteredEvent event = CustomerRegisteredEvent.builder()
                .customerEmail("a@b.com").build();
        listener.handleCustomerRegistered(event);
        verify(emailService).sendRegistrationWelcome(event);
    }

    @Test
    void handleContactSubmitted_delegatesToService() {
        ContactFormSubmittedEvent event = ContactFormSubmittedEvent.builder()
                .contactEmail("c@d.com").build();
        listener.handleContactSubmitted(event);
        verify(emailService).sendContactNotification(event);
    }

    @Test
    void handleOrderStatusChanged_delegatesToService() {
        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
                .orderId(2L).build();
        listener.handleOrderStatusChanged(event);
        verify(emailService).sendOrderStatusUpdate(event);
    }

    @Test
    void handleOrderDownloadReady_delegatesToService() {
        OrderDownloadReadyEvent event = OrderDownloadReadyEvent.builder()
                .orderId(3L).build();
        listener.handleOrderDownloadReady(event);
        verify(emailService).sendOrderDownloadReady(event);
    }

    @Test
    void handleCustomerPasswordChanged_delegatesToService() {
        CustomerPasswordChangedEvent event = CustomerPasswordChangedEvent.builder()
                .customerEmail("e@f.com").build();
        listener.handleCustomerPasswordChanged(event);
        verify(emailService).sendPasswordChangedNotification(event);
    }
}
