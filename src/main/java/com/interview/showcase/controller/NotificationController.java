package com.interview.showcase.controller;

import com.interview.showcase.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exists purely to demonstrate concept #10 end-to-end: two beans implement {@link NotificationService};
 * {@code /default} resolves the {@code @Primary} one (Email) via plain injection, while {@code /sms}
 * explicitly overrides that choice with {@code @Qualifier}.
 *
 * <p>Lombok copies the field-level {@code @Qualifier} onto the generated constructor parameter, so
 * {@code @RequiredArgsConstructor} still produces the exact same constructor as the hand-written version.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService defaultNotificationService; // @Primary -> Email

    @Qualifier("smsNotificationService")
    private final NotificationService smsNotificationService; // explicit @Qualifier -> Sms

    @GetMapping("/default/{recipient}")
    @PreAuthorize("hasRole('ADMIN')")
    public String notifyDefault(@PathVariable String recipient) {
        defaultNotificationService.notify(recipient, "Hello via default (primary) channel");
        return "Notified via " + defaultNotificationService.channel();
    }

    @GetMapping("/sms/{recipient}")
    @PreAuthorize("hasRole('ADMIN')")
    public String notifyBySms(@PathVariable String recipient) {
        smsNotificationService.notify(recipient, "Hello via explicitly-qualified SMS channel");
        return "Notified via " + smsNotificationService.channel();
    }
}
