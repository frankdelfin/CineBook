package com.cinebook.model;

/**
 * Schedule — Represents a movie screening schedule.
 *
 * OOP Concepts:
 * - Encapsulation: private fields with getters/setters
 * - Constructors: with and without ID
 * - Aggregation: references Movie via movie_id
 */
public class Schedule {

    private int scheduleId;
    private int movieId;
    private String movieTitle; // for display purposes
    private String room;
    private String showDate;
    private String showTime;

    // Constructor for new schedules (no ID yet)
    public Schedule(int movieId, String room, String showDate, String showTime) {
        this.movieId  = movieId;
        this.room     = room;
        this.showDate = showDate;
        this.showTime = showTime;
    }

    // Constructor for existing schedules (from database)
    public Schedule(int scheduleId, int movieId, String movieTitle,
                    String room, String showDate, String showTime) {
        this.scheduleId  = scheduleId;
        this.movieId     = movieId;
        this.movieTitle  = movieTitle;
        this.room        = room;
        this.showDate    = showDate;
        this.showTime    = showTime;
    }

    // Getters
    public int    getScheduleId() { return scheduleId; }
    public int    getMovieId()    { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public String getRoom()       { return room; }
    public String getShowDate()   { return showDate; }
    public String getShowTime()   { return showTime; }

    // Setters
    public void setScheduleId(int scheduleId)     { this.scheduleId = scheduleId; }
    public void setMovieId(int movieId)           { this.movieId = movieId; }
    public void setMovieTitle(String movieTitle)  { this.movieTitle = movieTitle; }
    public void setRoom(String room)              { this.room = room; }
    public void setShowDate(String showDate)      { this.showDate = showDate; }
    public void setShowTime(String showTime)      { this.showTime = showTime; }

    @Override
    public String toString() {
        return movieTitle + " | " + room + " | " + showDate + " " + showTime;
    }
}