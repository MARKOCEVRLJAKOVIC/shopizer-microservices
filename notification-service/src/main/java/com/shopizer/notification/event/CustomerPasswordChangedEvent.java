package com.shopizer.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPasswordChangedEvent {

    private String customerEmail;
    private String firstName;
    private String lastName;
    private String changeDate;
    private String storeName;
    private String storeEmail;
    private String locale;
    private String contextPath;
}
