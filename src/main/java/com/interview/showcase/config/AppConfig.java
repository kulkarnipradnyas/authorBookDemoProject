package com.interview.showcase.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * General {@code @Configuration} class. Every {@code @Bean} method here is, by default, Spring-{@code
 * singleton}-scoped (concept #9): the container creates the instance once and caches it, returning the same
 * instance for every injection point - you can prove this in a test by injecting it twice and asserting
 * {@code ==}.
 */
@Configuration
public class AppConfig {

    @Bean
    public AppMetricsRegistry appMetricsRegistry() {
        return AppMetricsRegistry.getInstance();
    }
}
