package com.interview.showcase.service.impl;

import com.interview.showcase.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Interview talking point (#10 - secondary bean): has no {@code @Primary}, so it is only ever injected when
 * explicitly requested with {@code @Qualifier("smsNotificationService")} (Spring's default qualifier name is
 * the bean/class name). See {@code NotificationController} for the explicit-selection example.
 */
@Service
@Slf4j
public class SmsNotificationService implements NotificationService {

    @Override
    public void notify(String recipient, String message) {
        log.info("[SMS] to={} message='{}'", recipient, message);
    }

    @Override
    public String channel() {
        return "SMS";
    }
}
