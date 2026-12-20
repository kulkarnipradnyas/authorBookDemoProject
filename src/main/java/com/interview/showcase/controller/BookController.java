package com.interview.showcase.controller;

import com.interview.showcase.config.AppMetricsRegistry;
import com.interview.showcase.dto.BookRequest;
import com.interview.showcase.dto.BookResponse;
import com.interview.showcase.service.BookService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Concept #5 (controller + service + repository + tests) lives in this slice: {@code BookController} ->
 * {@code BookService} -> {@code BookRepository}. See {@code BookControllerTest} (unit, mocked service),
 * {@code BookServiceTest} (unit, mocked repository), {@code BookRepositoryTest} (@DataJpaTest) and
 * {@code BookControllerIntegrationTest} (full Spring context + WireMock-stubbed Feign call).
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final AppMetricsRegistry appMetricsRegistry;

    @GetMapping
    public ResponseEntity<List<BookResponse>> listBooks(
            @RequestParam(value = "title", required = false) String title) {
        return ResponseEntity.ok(bookService.listBooks(title));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBook(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // defense-in-depth alongside the URL rule in SecurityConfig
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.createBook(request);
        return ResponseEntity.created(URI.create("/api/books/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Long>> getMetrics() {
        return ResponseEntity.ok(appMetricsRegistry.snapshot());
    }
}
