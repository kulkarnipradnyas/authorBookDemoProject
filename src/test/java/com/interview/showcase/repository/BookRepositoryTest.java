package com.interview.showcase.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.interview.showcase.entity.Author;
import com.interview.showcase.entity.Book;
import java.math.BigDecimal;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

/**
 * {@code @DataJpaTest} spins up only the JPA slice (embedded H2 + repositories), which is enough to prove
 * concepts #6 (eager/lazy) and #7 (query-based fetching) without the web layer.
 */
@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired private TestEntityManager entityManager;
    @Autowired private BookRepository bookRepository;
    @Autowired private AuthorRepository authorRepository;

    @Test
    void manyToOneAuthorIsFetchedEagerly() {
        Author author = authorRepository.save(Author.builder().name("Author A").country("UK").build());
        Book book = bookRepository.save(Book.builder()
                .title("Book A")
                .genre("Drama")
                .price(BigDecimal.TEN)
                .author(author)
                .build());
        entityManager.flush();
        entityManager.clear(); // detach everything -> next find() hits the DB fresh

        Book reloaded = bookRepository.findById(book.getId()).orElseThrow();
        entityManager.detach(reloaded);

        // EAGER: author is already initialized even though the persistence context is gone.
        assertThat(reloaded.getAuthor().getName()).isEqualTo("Author A");
    }

    @Test
    void oneToManyBooksAreLazyAndThrowOutsidePersistenceContext() {
        Author author = authorRepository.save(Author.builder().name("Author B").country("USA").build());
        bookRepository.save(Book.builder()
                .title("Book B")
                .genre("Drama")
                .price(BigDecimal.ONE)
                .author(author)
                .build());
        entityManager.flush();
        entityManager.clear();

        Author reloaded = authorRepository.findById(author.getId()).orElseThrow();
        entityManager.detach(reloaded); // simulate "outside the session" access

        // LAZY: touching the proxy once detached throws - the classic LazyInitializationException demo.
        assertThatThrownBy(() -> reloaded.getBooks().size())
                .isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void findByAuthorIdWithAuthorUsesJoinFetchAndAvoidsLazyException() {
        Author author = authorRepository.save(Author.builder().name("Author C").country("CA").build());
        bookRepository.save(Book.builder()
                .title("Book C")
                .genre("Sci-Fi")
                .price(new BigDecimal("15.00"))
                .author(author)
                .build());
        entityManager.flush();
        entityManager.clear();

        var books = bookRepository.findByAuthorIdWithAuthor(author.getId());

        assertThat(books).hasSize(1);
        entityManager.detach(books.get(0));
        // The JOIN FETCH already populated the author, so this does NOT throw even though detached.
        assertThat(books.get(0).getAuthor().getName()).isEqualTo("Author C");
    }

    @Test
    void derivedQueryMethodFiltersByTitleCaseInsensitively() {
        Author author = authorRepository.save(Author.builder().name("Author D").country("UK").build());
        bookRepository.save(Book.builder()
                .title("The Great Gatsby")
                .genre("Classic")
                .price(new BigDecimal("12.00"))
                .author(author)
                .build());

        var results = bookRepository.findByTitleContainingIgnoreCase("great gatsby");

        assertThat(results).hasSize(1);
    }

    @Test
    void nativeQueryFindsExpensiveBooks() {
        Author author = authorRepository.save(Author.builder().name("Author E").country("UK").build());
        bookRepository.save(Book.builder()
                .title("Cheap Book")
                .genre("Drama")
                .price(new BigDecimal("5.00"))
                .author(author)
                .build());
        bookRepository.save(Book.builder()
                .title("Pricey Book")
                .genre("Drama")
                .price(new BigDecimal("50.00"))
                .author(author)
                .build());

        var expensive = bookRepository.findExpensiveBooks(new BigDecimal("20.00"));

        assertThat(expensive).extracting(Book::getTitle).containsExactly("Pricey Book");
    }
}
