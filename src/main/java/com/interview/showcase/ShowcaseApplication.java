package com.interview.showcase;

import com.interview.showcase.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Entry point. Talking points for interview:
 * - {@link EnableFeignClients} activates declarative HTTP clients (concept #2).
 * - {@link EnableConfigurationProperties} binds typed, validated config (concept #8).
 */
@SpringBootApplication
@EnableFeignClients
@EnableConfigurationProperties(AppProperties.class)
public class ShowcaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShowcaseApplication.class, args);
    }
}
