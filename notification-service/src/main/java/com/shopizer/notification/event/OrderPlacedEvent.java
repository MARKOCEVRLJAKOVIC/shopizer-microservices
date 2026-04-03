package com.shopizer.notification.event;

import com.shopizer.notification.event.dto.OrderProductDto;
import com.shopizer.notification.event.dto.OrderTotalDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPlacedEvent {

    private Long orderId;
    private String customerEmail;
    private String customerFirstName;
    private String customerLastName;
    private String billingAddress;
    private String shippingAddress;
    private List<OrderProductDto> orderProducts;
    private List<OrderTotalDto> orderTotals;
    private String paymentType;
    private String shippingModuleCode;
    private String orderStatus;
    private String datePurchased;
    private String storeName;
    private String storeEmail;
    private String locale;
    private String contextPath;
}
