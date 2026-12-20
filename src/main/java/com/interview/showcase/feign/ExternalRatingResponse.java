package com.interview.showcase.feign;

/** Minimal shape matching JSONPlaceholder's {@code /posts/{id}} response, reused as a "rating" stand-in. */
public record ExternalRatingResponse(Long id, Long userId, String title, String body) {}
