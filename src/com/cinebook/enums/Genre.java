package com.cinebook.enums;

/**
 * Genre — Enum for movie genres.
 *
 * OOP Concept: Enum with display label
 */
public enum Genre {
    ACTION("Action"),
    COMEDY("Comedy"),
    DRAMA("Drama"),
    HORROR("Horror"),
    ROMANCE("Romance"),
    SCIFI("Sci-Fi"),
    THRILLER("Thriller"),
    ANIMATION("Animation");

    private final String label;

    Genre(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}