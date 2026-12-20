package com.interview.showcase.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Interview talking point (#8 - configuration & @ConfigurationProperties):
 * <ul>
 *   <li>Type-safe, immutable (record) binding of the {@code app.*} tree in application.yaml, instead of
 *       scattering {@code @Value("${app...}")} across the codebase.</li>
 *   <li>{@code @Validated} + JSR-380 annotations mean a misconfigured {@code app.pagination.default-page-size}
 *       fails fast at startup instead of blowing up later at request time.</li>
 *   <li>Registered via {@code @EnableConfigurationProperties(AppProperties.class)} on the main application
 *       class (constructor-binding friendly because it's a record).</li>
 * </ul>
 */
@ConfigurationProperties(prefix = "app")
@Validated
public record AppProperties(
        @NotBlank String environmentLabel,
        ExternalRating externalRating,
        Pagination pagination,
        Notification notification) {

    public record ExternalRating(@NotBlank String baseUrl) {}

    public record Pagination(@Min(1) int defaultPageSize) {}

    public record Notification(@NotBlank String defaultChannel) {}
}
