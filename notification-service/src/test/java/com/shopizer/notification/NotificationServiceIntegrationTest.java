package com.shopizer.notification;

import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import com.shopizer.notification.config.RabbitMQConfig;
import com.shopizer.notification.event.OrderPlacedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.mail.internet.MimeMessage;
import java.time.Duration;
import java.util.Collections;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Testcontainers
class NotificationServiceIntegrationTest {

    @Container
    static RabbitMQContainer rabbitMQ = new RabbitMQContainer("rabbitmq:3.12-management");

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(GreenMailConfiguration.aConfig().withUser("test", "test"))
            .withPerMethodLifecycle(false);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbitMQ::getHost);
        registry.add("spring.rabbitmq.port", rabbitMQ::getAmqpPort);
        registry.add("spring.mail.host", () -> "localhost");
        registry.add("spring.mail.port", () -> greenMail.getSmtp().getPort());
    }

    @Test
    void shouldReceiveOrderPlacedEventAndSendEmail() throws Exception {

        OrderPlacedEvent event = new OrderPlacedEvent();
        event.setOrderId(12345L);
        event.setCustomerEmail("customer@example.com");
        event.setCustomerFirstName("Marko");
        event.setStoreName("Test Shop");
        event.setStoreEmail("noreply@testshop.com");
        event.setOrderProducts(Collections.emptyList());
        event.setOrderTotals(Collections.emptyList());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.QUEUE_ORDER_PLACED,
                event
        );

        await().atMost(Duration.ofSeconds(5)).until(() -> greenMail.getReceivedMessages().length > 0);

        MimeMessage[] receivedMessages = greenMail.getReceivedMessages();
        assertEquals(1, receivedMessages.length);

        MimeMessage mail = receivedMessages[0];
        assertEquals("customer@example.com", mail.getAllRecipients()[0].toString());
        assertTrue(mail.getSubject().contains("Order Confirmation #12345"));

        String content = (String) mail.getContent();
        assertTrue(content.contains("Marko"), "Email body should contain customer name");
    }
}