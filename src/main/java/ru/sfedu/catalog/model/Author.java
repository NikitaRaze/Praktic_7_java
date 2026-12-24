package ru.sfedu.catalog.model;

public record Author(long id, String firstName, String lastName, int birthYear) {
    public String name() {
        return (lastName + " " + firstName).strip();
    }

    @Override public String toString() {
        return name();
    }
}
