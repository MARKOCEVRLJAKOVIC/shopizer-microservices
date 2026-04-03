package com.shopizer.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRegisteredEvent {

    private String customerEmail;
    private String firstName;
    private String lastName;
    private String userName;
    private String password;
    private String storeName;
    private String storeEmail;
    private String customerPortalUrl;
    private String locale;
    private String contextPath;
}
