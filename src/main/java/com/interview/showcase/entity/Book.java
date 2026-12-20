package com.interview.showcase.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Child side of the relationship.
 *
 * <p>Interview talking point (#6 - EAGER loading): {@code author} is fetched EAGERLY (the default for
 * {@code @ManyToOne}). Every time a {@code Book} is loaded we always need to show the author's name, so
 * Hibernate performs a SQL JOIN (or a second SELECT) immediately rather than lazily - there's no
 * meaningful "use case" where we'd want a Book without knowing its Author, so eager fetching here is a
 * deliberate choice, not an accident. Contrast with {@link Author#getBooks()} which is LAZY.
 *
 * <p>Lombok generates the getters/setters/builder/constructors/{@code toString()} below -
 * {@code @ToString} excludes {@code author} to keep logging cheap and avoid recursing into
 * {@code Author#toString()}.
 */
@Entity
@Table(name = "books")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "author")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String genre;

    private BigDecimal price;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;
}
