package com.shopizer.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDownloadReadyEvent {

    private Long orderId;
    private String customerEmail;
    private String firstName;
    private String lastName;
    private String customerPortalUrl;
    private String storeEmail;
    private String locale;
    private String contextPath;
}
