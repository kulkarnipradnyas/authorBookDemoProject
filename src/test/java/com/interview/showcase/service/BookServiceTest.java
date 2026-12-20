package com.interview.showcase.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.interview.showcase.config.AppMetricsRegistry;
import com.interview.showcase.dto.BookRequest;
import com.interview.showcase.dto.BookResponse;
import com.interview.showcase.entity.Author;
import com.interview.showcase.entity.Book;
import com.interview.showcase.exception.ResourceNotFoundException;
import com.interview.showcase.repository.AuthorRepository;
import com.interview.showcase.repository.BookRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Classic service-layer unit test: repository + collaborators mocked, only BookService logic under test. */
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private AuthorRepository authorRepository;
    @Mock private RatingEnrichmentService ratingEnrichmentService;
    @Mock private NotificationService notificationService;

    private BookService bookService;
    private Author author;
    private Book book;

    @BeforeEach
    void setUp() {
        // real singleton on purpose: cheap, in-memory, and exercising the actual Singleton under test
        // gives us more confidence than mocking it.
        bookService = new BookService(
                bookRepository,
                authorRepository,
                ratingEnrichmentService,
                notificationService,
                AppMetricsRegistry.getInstance());

        author = Author.builder().id(1L).name("J.K. Rowling").country("UK").build();
        book = Book.builder()
                .id(10L)
                .title("Harry Potter")
                .genre("Fantasy")
                .price(new BigDecimal("19.99"))
                .author(author)
                .build();
    }

    @Nested
    @DisplayName("listBooks")
    class ListBooks {

        @Test
        @DisplayName("returns all books enriched with external rating when no filter is supplied")
        void returnsAllBooksWhenNoFilter() {
            given(bookRepository.findAll()).willReturn(List.of(book));
            given(ratingEnrichmentService.fetchRating(10L)).willReturn("rated-by-source-1");

            List<BookResponse> result = bookService.listBooks(null);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).title()).isEqualTo("Harry Potter");
            assertThat(result.get(0).externalRating()).isEqualTo("rated-by-source-1");
        }

        @Test
        @DisplayName("delegates to the title-search query when a filter is supplied")
        void delegatesToTitleFilterQuery() {
            given(bookRepository.findByTitleContainingIgnoreCase("harry")).willReturn(List.of(book));
            given(ratingEnrichmentService.fetchRating(any())).willReturn("UNRATED");

            List<BookResponse> result = bookService.listBooks("harry");

            assertThat(result).hasSize(1);
            verify(bookRepository).findByTitleContainingIgnoreCase("harry");
        }
    }

    @Nested
    @DisplayName("getBook")
    class GetBook {

        @Test
        @DisplayName("throws ResourceNotFoundException for an unknown id")
        void throwsWhenMissing() {
            given(bookRepository.findById(99L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> bookService.getBook(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("createBook")
    class CreateBook {

        @Test
        @DisplayName("persists the book, notifies, and returns an enriched response")
        void createsBook() {
            var request = new BookRequest("New Book", "Drama", new BigDecimal("9.99"), 1L);
            given(authorRepository.findById(1L)).willReturn(Optional.of(author));
            given(bookRepository.save(any(Book.class))).willReturn(book);
            given(ratingEnrichmentService.fetchRating(any())).willReturn("UNRATED");

            BookResponse response = bookService.createBook(request);

            assertThat(response.title()).isEqualTo("Harry Potter"); // from mocked save() return
            verify(notificationService).notify("library-admins", "New book added: Harry Potter");
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when the author does not exist")
        void throwsWhenAuthorMissing() {
            var request = new BookRequest("New Book", "Drama", new BigDecimal("9.99"), 404L);
            given(authorRepository.findById(404L)).willReturn(Optional.empty());

            assertThatThrownBy(() -> bookService.createBook(request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
