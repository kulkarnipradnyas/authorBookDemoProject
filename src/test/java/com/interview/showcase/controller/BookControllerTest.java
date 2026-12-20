package com.interview.showcase.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.interview.showcase.config.AppMetricsRegistry;
import com.interview.showcase.dto.BookRequest;
import com.interview.showcase.dto.BookResponse;
import com.interview.showcase.security.BasicAuthSecurityConfig;
import com.interview.showcase.security.SecurityConfig;
import com.interview.showcase.service.BookService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * {@code @WebMvcTest} loads only the web layer (controller, Jackson, Spring Security filter chain) and
 * mocks the service, letting us verify HTTP status/JSON shape AND authorization rules (concept #11) in
 * isolation.
 */
@WebMvcTest(BookController.class)
@Import({SecurityConfig.class, BasicAuthSecurityConfig.class})
class BookControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockBean private BookService bookService;

    @MockBean private AppMetricsRegistry appMetricsRegistry;

    @Test
    void listBooksRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/books")).andExpect(status().isUnauthorized());
    }

    @Test
    void listBooksReturnsOkForAuthenticatedUser() throws Exception {
        given(bookService.listBooks(null))
                .willReturn(List.of(
                        new BookResponse(1L, "Harry Potter", "Fantasy", new BigDecimal("19.99"), "J.K. Rowling", "UNRATED")));

        mockMvc.perform(get("/api/books").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Harry Potter"));
    }

    @Test
    void metricsReturnsSnapshotForAuthenticatedUser() throws Exception {
        given(appMetricsRegistry.snapshot()).willReturn(Map.of("books", 3L));

        mockMvc.perform(get("/api/books/metrics").with(httpBasic("user", "user123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.books").value(3));
    }

    @Test
    void createBookIsForbiddenForPlainUserRole() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("user", "user123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"New","genre":"Drama","price":9.99,"authorId":1}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBookSucceedsForAdminRole() throws Exception {
        given(bookService.createBook(any(BookRequest.class)))
                .willReturn(new BookResponse(5L, "New", "Drama", new BigDecimal("9.99"), "Author X", "UNRATED"));

        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"New","genre":"Drama","price":9.99,"authorId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void createBookRejectsInvalidPayloadWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","genre":"Drama","price":-1,"authorId":1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBookRequiresAdminRole() throws Exception {
        mockMvc.perform(delete("/api/books/{id}", 1L).with(httpBasic("user", "user123")))
                .andExpect(status().isForbidden());
    }
}
