package com.interview.showcase.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.interview.showcase.dto.BookRequest;
import com.interview.showcase.entity.Author;
import com.interview.showcase.repository.AuthorRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Full end-to-end integration test for the single showcased endpoint family (concept #5): real Spring
 * context, real embedded H2 database, real HTTP (random port) + Spring Security filter chain, and a real
 * HTTP call over the wire to a WireMock server standing in for the external rating service - which also
 * exercises the Feign client (#2) and lets the circuit breaker (#3) participate normally.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BookControllerIntegrationTest {

    private static WireMockServer wireMockServer;

    @Autowired private TestRestTemplate restTemplate;
    @Autowired private AuthorRepository authorRepository;

    @BeforeAll
    static void startWireMock() {
        wireMockServer = new WireMockServer(0); // random free port
        wireMockServer.start();
        WireMock.configureFor("localhost", wireMockServer.port());
    }

    @AfterAll
    static void stopWireMock() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void registerWireMockPort(DynamicPropertyRegistry registry) {
        registry.add("wiremock.port", () -> wireMockServer.port());
    }

    @Test
    void createAndFetchBookEndToEndWithEnrichmentFromExternalService() {
        Author author = authorRepository.save(Author.builder().name("Integration Author").country("UK").build());

        wireMockServer.stubFor(WireMock.get(WireMock.urlMatching("/posts/.*"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "userId": 42, "title": "stub", "body": "stub-body"}
                                """)));

        var request = new BookRequest("Integration Test Book", "Drama", new BigDecimal("29.99"), author.getId());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("admin", "admin123");

        ResponseEntity<String> createResponse = restTemplate.exchange(
                "/api/books", HttpMethod.POST, new HttpEntity<>(request, headers), String.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(createResponse.getBody()).contains("Integration Test Book");
        assertThat(createResponse.getBody()).contains("rated-by-source-42"); // proves the Feign call happened

        HttpHeaders getHeaders = new HttpHeaders();
        getHeaders.setBasicAuth("user", "user123");
        ResponseEntity<String> getResponse = restTemplate.exchange(
                "/api/books?title=Integration", HttpMethod.GET, new HttpEntity<>(getHeaders), String.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).contains("Integration Test Book");
    }

    @Test
    void createBookIsRejectedForNonAdminUser() {
        var request = new BookRequest("Blocked Book", "Drama", new BigDecimal("1.00"), 1L);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("user", "user123");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/books", HttpMethod.POST, new HttpEntity<>(request, headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void fallbackRatingIsUsedWhenExternalServiceFails() {
        Author author = authorRepository.save(Author.builder().name("Fallback Author").country("UK").build());

        wireMockServer.stubFor(WireMock.get(WireMock.urlMatching("/posts/.*"))
                .willReturn(WireMock.aResponse().withStatus(500)));

        var request = new BookRequest("Fallback Book", "Drama", new BigDecimal("15.00"), author.getId());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBasicAuth("admin", "admin123");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/books", HttpMethod.POST, new HttpEntity<>(request, headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).contains("UNRATED"); // circuit breaker fallback kicked in
    }
}
