package com.interview.showcase.service;

import com.interview.showcase.feign.ExternalRatingClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Interview talking point (#3 - circuit breaker integration): wraps the {@link ExternalRatingClient} Feign
 * call with Resilience4j's {@code @CircuitBreaker}. Configuration (failure-rate threshold, sliding window,
 * wait duration) lives in {@code application.yaml} under {@code resilience4j.circuitbreaker}.
 *
 * <p>If the external call fails (or the breaker is OPEN because of recent failures), Resilience4j
 * transparently invokes {@link #fallbackRating} instead of propagating the exception - the book endpoint
 * stays available even when the third-party rating service is down.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RatingEnrichmentService {

    private static final String CIRCUIT_BREAKER_NAME = "externalRatingService";

    private final ExternalRatingClient externalRatingClient;

    @CircuitBreaker(name = CIRCUIT_BREAKER_NAME, fallbackMethod = "fallbackRating")
    public String fetchRating(Long bookId) {
        var response = externalRatingClient.getRating(bookId);
        return "rated-by-source-" + response.userId();
    }

    /**
     * Fallback signature must match the protected method's signature plus a trailing {@link Throwable}.
     */
    private String fallbackRating(Long bookId, Throwable throwable) {
        log.warn("External rating service unavailable for bookId={}, falling back. Reason: {}",
                bookId, throwable.toString());
        return "UNRATED";
    }
}
