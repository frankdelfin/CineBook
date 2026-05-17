package com.cinebook.model;

import com.cinebook.enums.Genre;

/**
 * Movie — Represents a movie in the system.
 *
 * OOP Concepts:
 * - Encapsulation: private fields with getters/setters
 * - Constructors: two constructors (with/without ID)
 */
public class Movie {

    private int movieId;
    private String title;
    private Genre genre;
    private int duration;
    private String rating;
    private double price;
    private String poster;

    // Constructor for new movies (no ID yet)
    public Movie(String title, Genre genre, int duration,
                 String rating, double price, String poster) {
        this.title    = title;
        this.genre    = genre;
        this.duration = duration;
        this.rating   = rating;
        this.price    = price;
        this.poster   = poster;
    }

    // Constructor for existing movies (from database)
    public Movie(int movieId, String title, Genre genre, int duration,
                 String rating, double price, String poster) {
        this.movieId  = movieId;
        this.title    = title;
        this.genre    = genre;
        this.duration = duration;
        this.rating   = rating;
        this.price    = price;
        this.poster   = poster;
    }

    // Getters
    public int    getMovieId()  { return movieId; }
    public String getTitle()    { return title; }
    public Genre  getGenre()    { return genre; }
    public int    getDuration() { return duration; }
    public String getRating()   { return rating; }
    public double getPrice()    { return price; }
    public String getPoster()   { return poster; }

    // Setters
    public void setMovieId(int movieId)    { this.movieId = movieId; }
    public void setTitle(String title)     { this.title = title; }
    public void setGenre(Genre genre)      { this.genre = genre; }
    public void setDuration(int duration)  { this.duration = duration; }
    public void setRating(String rating)   { this.rating = rating; }
    public void setPrice(double price)     { this.price = price; }
    public void setPoster(String poster)   { this.poster = poster; }

    @Override
    public String toString() {
        return title + " (" + genre + ")";
    }
}