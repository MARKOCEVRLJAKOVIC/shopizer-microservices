package com.shopizer.notification.service;

import com.shopizer.notification.event.*;
import com.shopizer.notification.event.dto.OrderProductDto;
import com.shopizer.notification.event.dto.OrderTotalDto;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import javax.mail.internet.MimeMessage;
import java.io.StringReader;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Tests that EmailNotificationService calls JavaMailSender.send() with the correct message.
 */
@ExtendWith(MockitoExtension.class)
class EmailNotificationServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private Configuration freemarkerConfig;

    @Mock
    private MimeMessage mimeMessage;

    private EmailNotificationService service;

    @BeforeEach
    void setUp() throws Exception {
        service = new EmailNotificationService(mailSender, freemarkerConfig);

        // Stub: return a trivial template for any template name
        Template dummyTemplate = new Template("test", new StringReader("Hello ${firstName!\"Customer\"}"), new Configuration(Configuration.VERSION_2_3_31));
        when(freemarkerConfig.getTemplate(anyString())).thenReturn(dummyTemplate);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
    }

    @Test
    void sendOrderConfirmation_sendsEmail() {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(100L)
                .customerEmail("buyer@shop.com")
                .customerFirstName("John")
                .customerLastName("Doe")
                .billingAddress("123 St")
                .orderProducts(Arrays.asList(OrderProductDto.builder().productName("X").sku("S").quantity(1).price("$10").build()))
                .orderTotals(Arrays.asList(OrderTotalDto.builder().module("total").code("total").value("$10").build()))
                .storeName("TestStore")
                .storeEmail("store@test.com")
                .orderStatus("ORDERED")
                .datePurchased("2026-04-02")
                .locale("en")
                .contextPath("/shop")
                .build();

        service.sendOrderConfirmation(event);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendRegistrationWelcome_sendsEmail() {
        CustomerRegisteredEvent event = CustomerRegisteredEvent.builder()
                .customerEmail("new@user.com")
                .firstName("Jane")
                .lastName("Doe")
                .userName("janedoe")
                .password("secret")
                .storeName("Store")
                .storeEmail("s@s.com")
                .customerPortalUrl("http://portal")
                .locale("en")
                .contextPath("/")
                .build();

        service.sendRegistrationWelcome(event);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendContactNotification_sendsEmail() {
        ContactFormSubmittedEvent event = ContactFormSubmittedEvent.builder()
                .contactName("Bob")
                .contactEmail("bob@b.com")
                .contactMessage("Hi")
                .subject("Question")
                .storeName("S")
                .storeEmail("s@s.com")
                .locale("en")
                .contextPath("/")
                .build();

        service.sendContactNotification(event);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendOrderStatusUpdate_sendsEmail() {
        OrderStatusChangedEvent event = OrderStatusChangedEvent.builder()
                .orderId(200L)
                .customerEmail("c@c.com")
                .firstName("F")
                .lastName("L")
                .orderStatus("SHIPPED")
                .statusDate("2026-04-01")
                .datePurchased("2026-03-30")
                .storeName("S")
                .storeEmail("s@s.com")
                .locale("en")
                .contextPath("/")
                .build();

        service.sendOrderStatusUpdate(event);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendOrderDownloadReady_sendsEmail() {
        OrderDownloadReadyEvent event = OrderDownloadReadyEvent.builder()
                .orderId(300L)
                .customerEmail("d@d.com")
                .firstName("D")
                .lastName("L")
                .customerPortalUrl("http://dl")
                .storeEmail("s@s.com")
                .locale("en")
                .contextPath("/")
                .build();

        service.sendOrderDownloadReady(event);

        verify(mailSender).send(mimeMessage);
    }

    @Test
    void sendPasswordChangedNotification_sendsEmail() {
        CustomerPasswordChangedEvent event = CustomerPasswordChangedEvent.builder()
                .customerEmail("p@p.com")
                .firstName("P")
                .lastName("W")
                .changeDate("2026-04-02 10:00")
                .storeName("S")
                .storeEmail("s@s.com")
                .locale("en")
                .contextPath("/")
                .build();

        service.sendPasswordChangedNotification(event);

        verify(mailSender).send(mimeMessage);
    }
}
