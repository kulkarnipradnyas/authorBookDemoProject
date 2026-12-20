package com.interview.showcase.service.impl;

import com.interview.showcase.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * Interview talking point (#10 - primary bean): marked {@link Primary} so that wherever
 * {@link NotificationService} is injected WITHOUT a qualifier (e.g. plain constructor injection in
 * {@code BookService}), Spring resolves the ambiguity between this bean and {@link SmsNotificationService}
 * by picking this one automatically.
 */
@Service
@Primary
@Slf4j
public class EmailNotificationService implements NotificationService {

    @Override
    public void notify(String recipient, String message) {
        log.info("[EMAIL] to={} message='{}'", recipient, message);
    }

    @Override
    public String channel() {
        return "EMAIL";
    }
}
