package com.cinebook.model;

/**
 * Booking — Represents a confirmed ticket booking.
 *
 * OOP Concepts:
 * - Encapsulation: private fields with getters/setters
 * - Composition: a Booking is composed of user, schedule, seat data
 * - Aggregation: references User, Schedule, Seat by ID
 */
public class Booking {

    private int bookingId;
    private int userId;
    private int scheduleId;
    private int seatId;
    private String movieTitle;
    private String seatNumber;
    private String seatType;
    private double totalPrice;
    private String bookingDate;
    private String status;

    // Constructor for new bookings
    public Booking(int userId, int scheduleId, int seatId,
                   String movieTitle, String seatNumber,
                   String seatType, double totalPrice,
                   String bookingDate) {
        this.userId      = userId;
        this.scheduleId  = scheduleId;
        this.seatId      = seatId;
        this.movieTitle  = movieTitle;
        this.seatNumber  = seatNumber;
        this.seatType    = seatType;
        this.totalPrice  = totalPrice;
        this.bookingDate = bookingDate;
        this.status      = "CONFIRMED";
    }

    // Constructor for existing bookings (from database)
    public Booking(int bookingId, int userId, int scheduleId, int seatId,
                   String movieTitle, String seatNumber, String seatType,
                   double totalPrice, String bookingDate, String status) {
        this.bookingId   = bookingId;
        this.userId      = userId;
        this.scheduleId  = scheduleId;
        this.seatId      = seatId;
        this.movieTitle  = movieTitle;
        this.seatNumber  = seatNumber;
        this.seatType    = seatType;
        this.totalPrice  = totalPrice;
        this.bookingDate = bookingDate;
        this.status      = status;
    }

    // Getters
    public int    getBookingId()   { return bookingId; }
    public int    getUserId()      { return userId; }
    public int    getScheduleId()  { return scheduleId; }
    public int    getSeatId()      { return seatId; }
    public String getMovieTitle()  { return movieTitle; }
    public String getSeatNumber()  { return seatNumber; }
    public String getSeatType()    { return seatType; }
    public double getTotalPrice()  { return totalPrice; }
    public String getBookingDate() { return bookingDate; }
    public String getStatus()      { return status; }

    // Setters
    public void setBookingId(int bookingId)      { this.bookingId = bookingId; }
    public void setStatus(String status)         { this.status = status; }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " — " + movieTitle +
               " | Seat " + seatNumber + " | ₱" + totalPrice;
    }
}