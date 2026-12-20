package com.interview.showcase.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Interview talking point (#2 - Feign client integration): a declarative HTTP client. Spring generates the
 * implementation at runtime; the {@code url} is externalized via {@code app.external-rating.base-url} so it
 * can point at JSONPlaceholder in dev and at a local WireMock stub in tests
 * (see {@code application-test.yaml} and {@code BookControllerIntegrationTest}).
 */
@FeignClient(name = "externalRatingClient", url = "${app.external-rating.base-url}")
public interface ExternalRatingClient {

    /**
     * Simulates calling a third-party "book rating" API. We piggy-back on JSONPlaceholder's
     * {@code /posts/{id}} endpoint purely as a free, publicly reachable stand-in.
     */
    @GetMapping("/posts/{id}")
    ExternalRatingResponse getRating(@PathVariable("id") Long bookId);
}
