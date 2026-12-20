package com.interview.showcase.service;

/**
 * Interview talking point (#9/#10 setup): a simple strategy interface with two implementations so we can
 * demonstrate {@code @Primary} vs {@code @Qualifier} bean selection (see
 * {@link com.interview.showcase.service.impl.EmailNotificationService} and
 * {@link com.interview.showcase.service.impl.SmsNotificationService}).
 */
public interface NotificationService {

    void notify(String recipient, String message);

    String channel();
}
