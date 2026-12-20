package com.interview.showcase.repository;

import com.interview.showcase.entity.Book;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Interview talking point (#7 - query-based fetching):
 * <ul>
 *   <li>{@link #findByTitleContainingIgnoreCase} - a <b>derived query method</b>; Spring Data parses the
 *       method name and generates the JPQL/SQL automatically.</li>
 *   <li>{@link #findByAuthorIdWithAuthor} - an explicit <b>JPQL query with JOIN FETCH</b>. This is the
 *       standard fix for the N+1 select problem: without {@code JOIN FETCH}, fetching N books would issue
 *       1 query for the books + N queries for each lazy/eager author lookup. With it, everything comes
 *       back in a single SQL statement.</li>
 *   <li>{@link #findExpensiveBooks} - a <b>native SQL query</b>, useful when you need a DB-specific
 *       feature that JPQL doesn't expose.</li>
 * </ul>
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByGenreOrderByPriceAsc(String genre);

    Optional<Book> findByIdAndAuthor_Country(Long id, String country);

    @Query("SELECT b FROM Book b JOIN FETCH b.author a WHERE a.id = :authorId")
    List<Book> findByAuthorIdWithAuthor(@Param("authorId") Long authorId);

    @Query(value = "SELECT * FROM books WHERE price > :minPrice ORDER BY price DESC", nativeQuery = true)
    List<Book> findExpensiveBooks(@Param("minPrice") BigDecimal minPrice);
}
