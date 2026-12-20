package com.interview.showcase.service;

import com.interview.showcase.config.AppMetricsRegistry;
import com.interview.showcase.dto.BookRequest;
import com.interview.showcase.dto.BookResponse;
import com.interview.showcase.entity.Author;
import com.interview.showcase.entity.Book;
import com.interview.showcase.exception.ResourceNotFoundException;
import com.interview.showcase.repository.AuthorRepository;
import com.interview.showcase.repository.BookRepository;

import java.util.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer (concept #5) for the single showcased endpoint family: {@code /api/books}.
 *
 * <p>Notable wiring:
 * <ul>
 *   <li>{@code NotificationService} is injected WITHOUT a qualifier -> Spring resolves it to
 *       {@code EmailNotificationService} because that bean is {@code @Primary} (concept #10).</li>
 *   <li>{@code AppMetricsRegistry} is the Spring-managed singleton bean described in
 *       {@link com.interview.showcase.config.AppConfig} (concept #9).</li>
 *   <li>{@link #getBook(Long)} is {@code @Transactional} so the LAZY {@code author.getBooks()} collection
 *       could still be traversed inside this method without a {@code LazyInitializationException}
 *       (concept #6) - demonstrated in the repository test instead, where we show the exception WITHOUT a
 *       transaction, and the fix WITH one / with a fetch join.</li>
 * </ul>
 *
 * <p>Lombok's {@code @RequiredArgsConstructor} generates the constructor injecting every {@code final}
 * field below, equivalent to the explicit constructor this class used to hand-write.
 */
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final RatingEnrichmentService ratingEnrichmentService;
    private final NotificationService notificationService; // resolves to @Primary EmailNotificationService
    private final AppMetricsRegistry appMetricsRegistry; // Spring-managed singleton

    @Transactional(readOnly = true)
    public List<BookResponse> listBooks(String titleFilter) {
        appMetricsRegistry.recordHit("GET /api/books");
        List<Book> books = (titleFilter == null || titleFilter.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByTitleContainingIgnoreCase(titleFilter);
        return books.stream()
                .map(book -> BookResponse.from(book, ratingEnrichmentService.fetchRating(book.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getBook(Long id) {
        appMetricsRegistry.recordHit("GET /api/books/" + id);
        Book book = bookRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return BookResponse.from(book, ratingEnrichmentService.fetchRating(book.getId()));
    }

    @Transactional
    public BookResponse createBook(BookRequest request) {
        appMetricsRegistry.recordHit("POST /api/books");
        Author author = authorRepository
                .findById(request.authorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + request.authorId()));

        Book book = Book.builder()
                .title(request.title())
                .genre(request.genre())
                .price(request.price())
                .author(author)
                .build();
        Book saved = bookRepository.save(book);

        notificationService.notify("library-admins", "New book added: " + saved.getTitle());

        return BookResponse.from(saved, ratingEnrichmentService.fetchRating(saved.getId()));
    }

    @Transactional
    public void deleteBook(Long id) {
        appMetricsRegistry.recordHit("DELETE /api/books/" + id);
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found: " + id);
        }
        bookRepository.deleteById(id);
    }
}
