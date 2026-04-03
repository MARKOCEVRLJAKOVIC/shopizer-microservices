package com.shopizer.notification.service;

import com.shopizer.notification.event.*;
import com.shopizer.notification.event.dto.OrderProductDto;
import com.shopizer.notification.event.dto.OrderTotalDto;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import javax.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmailNotificationService {

    private static final Logger LOG = LoggerFactory.getLogger(EmailNotificationService.class);

    private final JavaMailSender mailSender;
    private final Configuration freemarkerConfig;

    public EmailNotificationService(JavaMailSender mailSender, Configuration freemarkerConfig) {
        this.mailSender = mailSender;
        this.freemarkerConfig = freemarkerConfig;
    }

    // 1. Order Confirmation (sendOrderEmail)
    public void sendOrderConfirmation(OrderPlacedEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("orderId", event.getOrderId());
        model.put("customerFirstName", event.getCustomerFirstName());
        model.put("customerLastName", event.getCustomerLastName());
        model.put("billingAddress", event.getBillingAddress());
        model.put("shippingAddress", event.getShippingAddress());
        model.put("orderProducts", event.getOrderProducts());
        model.put("orderTotals", event.getOrderTotals());
        model.put("paymentType", event.getPaymentType());
        model.put("shippingModuleCode", event.getShippingModuleCode());
        model.put("orderStatus", event.getOrderStatus());
        model.put("datePurchased", event.getDatePurchased());
        model.put("storeName", event.getStoreName());

        String subject = String.format("[%s] Order Confirmation #%d", event.getStoreName(), event.getOrderId());

        sendTemplateEmail(
                event.getStoreEmail(),
                event.getCustomerEmail(),
                subject,
                "order-confirmation.ftl",
                model
        );
    }

    // 2. Customer Registration (sendRegistrationEmail)
    public void sendRegistrationWelcome(CustomerRegisteredEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("firstName", event.getFirstName());
        model.put("lastName", event.getLastName());
        model.put("userName", event.getUserName());
        model.put("password", event.getPassword());
        model.put("storeName", event.getStoreName());
        model.put("customerPortalUrl", event.getCustomerPortalUrl());

        String subject = String.format("Welcome to %s!", event.getStoreName());

        sendTemplateEmail(
                event.getStoreEmail(),
                event.getCustomerEmail(),
                subject,
                "customer-registration.ftl",
                model
        );
    }

    // 3. Contact Form (sendContactEmail)
    public void sendContactNotification(ContactFormSubmittedEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("contactName", event.getContactName());
        model.put("contactEmail", event.getContactEmail());
        model.put("contactMessage", event.getContactMessage());
        model.put("subject", event.getSubject());
        model.put("storeName", event.getStoreName());

        String subject = String.format("Contact Form: %s", event.getSubject());

        // Contact emails go TO the store owner
        sendTemplateEmail(
                event.getStoreEmail(),
                event.getStoreEmail(),
                subject,
                "contact-form.ftl",
                model
        );
    }

    // 4. Order Status Update (sendUpdateOrderStatusEmail)
    public void sendOrderStatusUpdate(OrderStatusChangedEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("orderId", event.getOrderId());
        model.put("firstName", event.getFirstName());
        model.put("lastName", event.getLastName());
        model.put("orderStatus", event.getOrderStatus());
        model.put("statusDate", event.getStatusDate());
        model.put("statusComments", event.getStatusComments());
        model.put("datePurchased", event.getDatePurchased());
        model.put("storeName", event.getStoreName());

        String subject = String.format("[%s] Order #%d Status Update", event.getStoreName(), event.getOrderId());

        sendTemplateEmail(
                event.getStoreEmail(),
                event.getCustomerEmail(),
                subject,
                "order-status-update.ftl",
                model
        );
    }

    // 5. Order Download Ready (sendOrderDownloadEmail)
    public void sendOrderDownloadReady(OrderDownloadReadyEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("orderId", event.getOrderId());
        model.put("firstName", event.getFirstName());
        model.put("lastName", event.getLastName());
        model.put("customerPortalUrl", event.getCustomerPortalUrl());
        model.put("storeEmail", event.getStoreEmail());

        String subject = String.format("Your Download for Order #%d is Ready", event.getOrderId());

        sendTemplateEmail(
                event.getStoreEmail(),
                event.getCustomerEmail(),
                subject,
                "order-download.ftl",
                model
        );
    }

    // 6. Password Changed (changePasswordNotificationEmail)
    public void sendPasswordChangedNotification(CustomerPasswordChangedEvent event) {
        Map<String, Object> model = new HashMap<>();
        model.put("firstName", event.getFirstName());
        model.put("lastName", event.getLastName());
        model.put("changeDate", event.getChangeDate());
        model.put("storeName", event.getStoreName());

        String subject = String.format("[%s] Password Changed", event.getStoreName());

        sendTemplateEmail(
                event.getStoreEmail(),
                event.getCustomerEmail(),
                subject,
                "password-changed.ftl",
                model
        );
    }

    // Shared helper
    private void sendTemplateEmail(String fromEmail, String toEmail,
                                    String subject, String templateName,
                                    Map<String, Object> model) {
        try {
            Template template = freemarkerConfig.getTemplate(templateName);
            String htmlBody = FreeMarkerTemplateUtils.processTemplateIntoString(template, model);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(message);
            LOG.info("Email sent to {} [template={}]", toEmail, templateName);

        } catch (Exception e) {
            LOG.error("Failed to send email to {} [template={}]", toEmail, templateName, e);
        }
    }
}
