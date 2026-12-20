package com.interview.showcase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Inbound payload for creating a {@code Book}. Records give us immutability for free (concept tie-in). */
public record BookRequest(
        @NotBlank(message = "title must not be blank") String title,
        @NotBlank(message = "genre must not be blank") String genre,
        @NotNull @DecimalMin(value = "0.0", inclusive = true, message = "price must not be negative") BigDecimal price,
        @NotNull(message = "authorId is required") Long authorId) {}
