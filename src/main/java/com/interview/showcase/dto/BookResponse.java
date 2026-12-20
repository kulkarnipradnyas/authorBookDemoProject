package com.interview.showcase.dto;

import com.interview.showcase.entity.Book;
import java.math.BigDecimal;

/**
 * Outbound representation of a {@code Book}, enriched with data fetched from an external service via the
 * Feign client (see {@link com.interview.showcase.feign.ExternalRatingClient}). Keeping this separate from
 * the JPA entity means the external/derived field never gets accidentally persisted.
 */
public record BookResponse(
        Long id,
        String title,
        String genre,
        BigDecimal price,
        String authorName,
        String externalRating) {

    public static BookResponse from(Book book, String externalRating) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getGenre(),
                book.getPrice(),
                book.getAuthor().getName(),
                externalRating);
    }
}
