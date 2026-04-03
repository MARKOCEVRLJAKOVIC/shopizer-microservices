package com.shopizer.notification.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactFormSubmittedEvent {

    private String contactName;
    private String contactEmail;
    private String contactMessage;
    private String subject;
    private String storeName;
    private String storeEmail;
    private String locale;
    private String contextPath;
}
