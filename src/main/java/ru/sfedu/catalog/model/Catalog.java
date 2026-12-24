package ru.sfedu.catalog.model;

import java.util.List;

public record Catalog(List<Book> books, List<Author> authors) {}
