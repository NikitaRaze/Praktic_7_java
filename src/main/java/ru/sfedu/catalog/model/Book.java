package ru.sfedu.catalog.model;

public record Book(long id, String title, String isbn, int year, Author author) {}
