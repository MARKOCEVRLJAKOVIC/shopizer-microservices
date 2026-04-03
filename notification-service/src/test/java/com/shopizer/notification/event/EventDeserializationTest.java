package com.shopizer.notification.event;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopizer.notification.event.dto.OrderProductDto;
import com.shopizer.notification.event.dto.OrderTotalDto;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verify that all 6 event DTOs correctly serialize / deserialize from JSON.
 */
class EventDeserializationTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void shouldDeserializeOrderPlacedEvent() throws Exception {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .orderId(1001L)
                .customerEmail("john@example.com")
                .customerFirstName("John")
                .customerLastName("Doe")
                .billingAddress("123 Main St")
                .shippingAddress("456 Elm St")
                .orderProducts(Arrays.asList(
                        OrderProductDto.builder()
                                .productName("Widget")
                                .sku("WDG-001")
                                .quantity(2)
                                .price("$19.99")
                                .build()
                ))
                .orderTotals(Arrays.asList(
                        OrderTotalDto.builder()
                                .module("total")
                                .code("order.total.total")
                                .text("Total")
                                .value("$39.98")
                                .build()
                ))
                .paymentType("CREDITCARD")
                .shippingModuleCode("usps")
                .orderStatus("ORDERED")
                .datePurchased("2026-04-02")
                .storeName("TestStore")
                .storeEmail("store@test.com")
                .locale("en")
                .contextPath("/shop")
                .build();

        String json = mapper.writeValueAsString(event);
        OrderPlacedEvent deserialized = mapper.readValue(json, OrderPlacedEvent.class);

        assertEquals(1001L, deserialized.getOrderId());
        assertEquals("john@example.com", deserialized.getCustomerEmail());
        assertEquals(1, deserialized.getOrderProducts().size());
        assertEquals("WDG-001", deserialized.getOrderProducts().get(0).getSku());
        assertEquals(1, deserialized.getOrderTotals().size());
    }

    @Test
    void shouldDeserializeCustomerRegisteredEvent() throws Exception {
        String json = "{\"customerEmail\":\"jane@test.com\",\"firstName\":\"Jane\",\"lastName\":\"Doe\","
                + "\"userName\":\"janedoe\",\"password\":\"secret123\","
                + "\"storeName\":\"MyStore\",\"storeEmail\":\"store@test.com\","
                + "\"customerPortalUrl\":\"http://localhost/customer\","
                + "\"locale\":\"en\",\"contextPath\":\"/shop\"}";

        CustomerRegisteredEvent event = mapper.readValue(json, CustomerRegisteredEvent.class);

        assertEquals("jane@test.com", event.getCustomerEmail());
        assertEquals("Jane", event.getFirstName());
        assertEquals("janedoe", event.getUserName());
        assertEquals("secret123", event.getPassword());
    }

    @Test
    void shouldDeserializeContactFormSubmittedEvent() throws Exception {
        String json = "{\"contactName\":\"Bob\",\"contactEmail\":\"bob@test.com\","
                + "\"contactMessage\":\"Hello!\",\"subject\":\"Inquiry\","
                + "\"storeName\":\"Shop\",\"storeEmail\":\"owner@shop.com\","
                + "\"locale\":\"en\",\"contextPath\":\"/\"}";

        ContactFormSubmittedEvent event = mapper.readValue(json, ContactFormSubmittedEvent.class);

        assertEquals("Bob", event.getContactName());
        assertEquals("bob@test.com", event.getContactEmail());
        assertEquals("Hello!", event.getContactMessage());
    }

    @Test
    void shouldDeserializeOrderStatusChangedEvent() throws Exception {
        String json = "{\"orderId\":2002,\"customerEmail\":\"c@t.com\","
                + "\"firstName\":\"A\",\"lastName\":\"B\","
                + "\"orderStatus\":\"SHIPPED\",\"statusDate\":\"2026-04-01\","
                + "\"statusComments\":\"On its way\",\"datePurchased\":\"2026-03-30\","
                + "\"storeName\":\"S\",\"storeEmail\":\"s@s.com\","
                + "\"locale\":\"en\",\"contextPath\":\"/\"}";

        OrderStatusChangedEvent event = mapper.readValue(json, OrderStatusChangedEvent.class);

        assertEquals(2002L, event.getOrderId());
        assertEquals("SHIPPED", event.getOrderStatus());
        assertEquals("On its way", event.getStatusComments());
    }

    @Test
    void shouldDeserializeOrderDownloadReadyEvent() throws Exception {
        String json = "{\"orderId\":3003,\"customerEmail\":\"dl@t.com\","
                + "\"firstName\":\"X\",\"lastName\":\"Y\","
                + "\"customerPortalUrl\":\"http://portal\","
                + "\"storeEmail\":\"s@s.com\",\"locale\":\"en\",\"contextPath\":\"/\"}";

        OrderDownloadReadyEvent event = mapper.readValue(json, OrderDownloadReadyEvent.class);

        assertEquals(3003L, event.getOrderId());
        assertEquals("http://portal", event.getCustomerPortalUrl());
    }

    @Test
    void shouldDeserializeCustomerPasswordChangedEvent() throws Exception {
        String json = "{\"customerEmail\":\"pw@t.com\","
                + "\"firstName\":\"P\",\"lastName\":\"W\","
                + "\"changeDate\":\"2026-04-02 10:00\","
                + "\"storeName\":\"Shop\",\"storeEmail\":\"s@s.com\","
                + "\"locale\":\"en\",\"contextPath\":\"/\"}";

        CustomerPasswordChangedEvent event = mapper.readValue(json, CustomerPasswordChangedEvent.class);

        assertEquals("pw@t.com", event.getCustomerEmail());
        assertEquals("2026-04-02 10:00", event.getChangeDate());
    }
}
