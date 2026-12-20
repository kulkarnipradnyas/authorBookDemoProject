package com.interview.showcase.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds {@code jwt.*} properties.
 *
 * <pre>
 * jwt:
 *   enabled: true
 *   secret: "change-me-change-me-change-me-change-me" # >= 256 bits for HS256
 *   expiration-ms: 3600000
 * </pre>
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** Toggles JWT auth (true) vs HTTP Basic auth (false/absent). See {@code @ConditionalOnProperty}. */
    private boolean enabled = false;

    private String secret = "change-me-change-me-change-me-change-me-32b";

    private long expirationMs = 3_600_000L;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public void setExpirationMs(long expirationMs) {
        this.expirationMs = expirationMs;
    }
}
