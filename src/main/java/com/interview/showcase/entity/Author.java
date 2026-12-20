package com.interview.showcase.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Parent side of a one-to-many relationship.
 *
 * <p>Interview talking point (#6 - LAZY loading): {@code books} is fetched LAZILY by default for
 * {@code @OneToMany}. Hibernate only issues the second SELECT for {@code author.getBooks()} when the
 * collection is actually accessed, and only works while the persistence context/session is open
 * (otherwise it throws {@code LazyInitializationException}). This avoids loading every author's full
 * book list just to read the author's name.
 *
 * <p>Lombok generates the getters/setters/builder/constructors/{@code toString()} below -
 * {@code @ToString} excludes {@code books} to avoid accidentally triggering lazy initialization (or an
 * infinite loop with {@code Book#toString()}) just by logging an {@code Author}.
 */
@Entity
@Table(name = "authors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = "books")
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String country;

    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Book> books = new ArrayList<>();
}
