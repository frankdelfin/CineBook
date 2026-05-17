package com.cinebook.model;

import com.cinebook.enums.SeatType;

/**
 * Seat — Represents a cinema seat for a specific schedule.
 *
 * OOP Concepts:
 * - Encapsulation: private fields with getters/setters
 * - Composition: belongs to a Schedule
 * - Uses SeatType advanced enum
 */
public class Seat {

    private int seatId;
    private int scheduleId;
    private String seatNumber;
    private SeatType seatType;
    private boolean isTaken;

    // Constructor for new seats
    public Seat(int scheduleId, String seatNumber, SeatType seatType) {
        this.scheduleId  = scheduleId;
        this.seatNumber  = seatNumber;
        this.seatType    = seatType;
        this.isTaken     = false;
    }

    // Constructor for existing seats (from database)
    public Seat(int seatId, int scheduleId, String seatNumber,
                SeatType seatType, boolean isTaken) {
        this.seatId      = seatId;
        this.scheduleId  = scheduleId;
        this.seatNumber  = seatNumber;
        this.seatType    = seatType;
        this.isTaken     = isTaken;
    }

    // Getters
    public int      getSeatId()     { return seatId; }
    public int      getScheduleId() { return scheduleId; }
    public String   getSeatNumber() { return seatNumber; }
    public SeatType getSeatType()   { return seatType; }
    public boolean  isTaken()       { return isTaken; }

    // Setters
    public void setSeatId(int seatId)           { this.seatId = seatId; }
    public void setScheduleId(int scheduleId)   { this.scheduleId = scheduleId; }
    public void setSeatNumber(String seatNumber){ this.seatNumber = seatNumber; }
    public void setSeatType(SeatType seatType)  { this.seatType = seatType; }
    public void setTaken(boolean taken)         { this.isTaken = taken; }

    @Override
    public String toString() {
        return seatNumber + " (" + seatType.getLabel() + ")";
    }
}