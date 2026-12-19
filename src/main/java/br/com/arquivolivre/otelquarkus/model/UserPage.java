package br.com.arquivolivre.otelquarkus.model;

import java.util.List;

/** One page of users with paging metadata. */
public record UserPage(List<User> items, int page, int size, long totalElements, int totalPages) {}
